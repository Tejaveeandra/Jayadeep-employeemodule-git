package com.employee.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.employee.dto.BasicInfoDTO;
import com.employee.dto.EmployeeOnboardingDTO;
import com.employee.dto.RemainingTabsDTO;
import com.employee.dto.RemainingTabsResponseDTO;
import com.employee.dto.TempPayrollIdResponseDTO;
import com.employee.entity.BankDetails;
import com.employee.entity.EmpaddressInfo;
import com.employee.entity.EmpDetails;
import com.employee.entity.EmpDocuments;
import com.employee.entity.EmpExperienceDetails;
import com.employee.entity.EmpFamilyDetails;
import com.employee.entity.EmpQualification;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.Campus;
import com.employee.exception.ResourceNotFoundException;
import com.employee.repository.CampusRepository;
import com.employee.repository.EmpaddressInfoRepository;
import com.employee.repository.EmpDetailsRepository;
import com.employee.repository.EmpDocumentsRepository;
import com.employee.repository.EmpExperienceDetailsRepository;
import com.employee.repository.EmpFamilyDetailsRepository;
import com.employee.repository.EmpQualificationRepository;
import com.employee.repository.EmployeeCheckListStatusRepository;
import com.employee.repository.EmployeeRepository;
import com.employee.repository.SkillTestDetailsRepository;
import com.employee.repository.BankDetailsRepository;

@Service
@Transactional
public class EmployeeOnboardingService {

	private static final Logger logger = LoggerFactory.getLogger(EmployeeOnboardingService.class);

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private EmpDetailsRepository empDetailsRepository;

	@Autowired
	private EmpaddressInfoRepository empaddressInfoRepository;

	@Autowired
	private EmpFamilyDetailsRepository empFamilyDetailsRepository;

	@Autowired
	private EmpExperienceDetailsRepository empExperienceDetailsRepository;

	@Autowired
	private EmpQualificationRepository empQualificationRepository;

	@Autowired
	private EmpDocumentsRepository empDocumentsRepository;

	@Autowired
	private BankDetailsRepository bankDetailsRepository;

	@Autowired
	private CampusRepository campusRepository;

	@Autowired
	private SkillTestDetailsRepository skillTestDetailsRepository;

	@Autowired
	private EmployeeCheckListStatusRepository employeeCheckListStatusRepository;

	@Autowired
	private EmployeeService employeeService; // Autowire to access helper methods

	@Autowired
	private EmployeeValidationService employeeValidationService;

	@Autowired
	private EmployeeEntityPreparationService entityPreparationService;

	/**
	 * Generate or validate temp_payroll_id for NEW Employee
	 * 
	 * This method creates a NEW employee and handles temp_payroll_id generation with validation logic:
	 * 1. If tempPayrollId is provided from frontend:
	 *    - Check if it exists in SkillTestDetails table
	 *    - If exists, use it (don't generate new one)
	 *    - If not exists in SkillTestDetails, throw error
	 * 
	 * 2. If tempPayrollId is NOT provided from frontend:
	 *    - Check aadharNum + phoneNumber in SkillTestDetails table
	 *    - If found, cannot generate (employee already exists in SkillTestDetails)
	 *    - If not found, generate new tempPayrollId
	 * 
	 * 3. Generation logic:
	 *    - Get campus code from BasicInfoDTO.campusId
	 *    - Format: TEMP{campusCode}{4-digit-number}
	 *    - Check max tempPayrollId in BOTH SkillTestDetails and Employee tables
	 *    - Generate next number (increment from max)
	 * 
	 * @param hrEmployeeId HR Employee ID (emp_id) - used for created_by field (the recruiter creating the new employee)
	 * @param basicInfo BasicInfoDTO containing employee details, campusId, aadharNum, primaryMobileNo, and optional tempPayrollId
	 * @return TempPayrollIdResponseDTO containing tempPayrollId and the auto-generated employee ID
	 */
	@Transactional
	public TempPayrollIdResponseDTO generateOrValidateTempPayrollId(Integer hrEmployeeId, BasicInfoDTO basicInfo) {

		logger.info("Creating NEW employee and generating/validating temp_payroll_id. HR Employee ID (created_by): {}", hrEmployeeId);

		// Validate BasicInfoDTO
		if (basicInfo == null) {
			throw new ResourceNotFoundException("Basic Info is required");
		}

		// Use validation service to validate basic info
		// Create a partial EmployeeOnboardingDTO with just basicInfo for validation
		try {
			EmployeeOnboardingDTO partialOnboardingDTO = new EmployeeOnboardingDTO();
			partialOnboardingDTO.setBasicInfo(basicInfo);
			// Validate basic info using validation service
			employeeValidationService.validateOnboardingData(partialOnboardingDTO);
			employeeValidationService.performPreFlightChecks(partialOnboardingDTO);
		} catch (Exception e) {
			logger.error("❌ ERROR: Employee onboarding validation failed in generateOrValidateTempPayrollId. Error: {}",
					e.getMessage(), e);
			throw e;
		}

		// Step 1: Validate HR Employee exists (for created_by) and get HR employee's campus
		Employee hrEmployee = employeeRepository.findById(hrEmployeeId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"HR Employee not found with emp_id: " + hrEmployeeId));

		// Step 2: Get Campus from HR Employee's campus_id (not from new employee's campusId)
		Campus campus = hrEmployee.getCampus_id();
		if (campus == null) {
			throw new ResourceNotFoundException(
					"HR Employee (emp_id: " + hrEmployeeId + ") does not have a campus assigned. Cannot generate temp_payroll_id.");
		}

		// Validate campus is active
		if (campus.getIsActive() == null || campus.getIsActive() != 1) {
			throw new ResourceNotFoundException(
					"HR Employee's campus (campus_id: " + campus.getCampusId() + ") is not active. Cannot generate temp_payroll_id.");
		}

		int campusCodeInt = campus.getCode();
		if (campusCodeInt == 0) {
			throw new ResourceNotFoundException(
					"Campus code is 0 or not set for HR Employee's campus_id: " + campus.getCampusId() +
							". Cannot generate temp_payroll_id.");
		}

		String campusCode = String.valueOf(campusCodeInt);
		String baseKey = "TEMP" + campusCode; // e.g., "TEMP1062"
		logger.info("Base key for temp_payroll_id generation using HR Employee's campus code: {}", baseKey);

		// Step 3: Check if tempPayrollId is provided from frontend
		String tempPayrollIdFromFrontend = basicInfo.getTempPayrollId();

		// Step 4: Get aadharNum and phoneNumber from BasicInfoDTO (only needed if tempPayrollId is NOT provided)
		String aadharNum = basicInfo.getAadharNum();
		Long phoneNumber = basicInfo.getPrimaryMobileNo();

		logger.info("Received values - tempPayrollId: '{}', aadharNum: '{}', phoneNumber: {}",
				tempPayrollIdFromFrontend, aadharNum, phoneNumber);

		// Validate aadharNum and phoneNumber ONLY if tempPayrollId is NOT provided (for generation)
		if (tempPayrollIdFromFrontend == null || tempPayrollIdFromFrontend.trim().isEmpty()) {
			if (aadharNum == null || aadharNum.trim().isEmpty()) {
				logger.error("❌ Validation failed: aadharNum is null or empty. Received BasicInfoDTO: {}", basicInfo);
				throw new ResourceNotFoundException(
						"Aadhaar number (aadharNum) is required for temp_payroll_id generation when tempPayrollId is not provided. Please provide 'aadharNum' field in the request body.");
			}

			if (phoneNumber == null) {
				logger.error("❌ Validation failed: primaryMobileNo is null. Received BasicInfoDTO: {}", basicInfo);
				throw new ResourceNotFoundException(
						"Phone number (primaryMobileNo) is required for temp_payroll_id generation when tempPayrollId is not provided. Please provide 'primaryMobileNo' field in the request body.");
			}
		}

		// Step 5: Handle tempPayrollId validation/generation
		String finalTempPayrollId = null;
		Employee employee = null;
		boolean isUpdate = false;

		if (tempPayrollIdFromFrontend != null && !tempPayrollIdFromFrontend.trim().isEmpty()) {
			// Case 1: tempPayrollId is provided from frontend
			tempPayrollIdFromFrontend = tempPayrollIdFromFrontend.trim();
			logger.info("tempPayrollId provided from frontend: {}", tempPayrollIdFromFrontend);

			// Check if it exists in SkillTestDetails table
			Optional<com.employee.entity.SkillTestDetails> skillTestDetails = skillTestDetailsRepository
					.findByTempPayrollId(tempPayrollIdFromFrontend);

			if (skillTestDetails.isPresent()) {
				// tempPayrollId exists in SkillTestDetails - use it
				logger.info("✅ tempPayrollId '{}' found in SkillTestDetails table. Using existing tempPayrollId.",
						tempPayrollIdFromFrontend);

				// Check if it already exists in Employee table
				Optional<Employee> existingEmployee = employeeRepository.findByTempPayrollId(tempPayrollIdFromFrontend);
				if (existingEmployee.isPresent()) {
					// UPDATE MODE: Employee with this tempPayrollId already exists - update it
					employee = existingEmployee.get();
					isUpdate = true;
					logger.info("🔄 UPDATE MODE: Employee with temp_payroll_id '{}' already exists (emp_id: {}). Updating existing employee.",
							tempPayrollIdFromFrontend, employee.getEmp_id());

					// DO NOT update app status here - it will be set in saveRemainingTabs method
					// Status updates should only happen in remaining tabs method

					// Update existing employee with new data from BasicInfoDTO
					entityPreparationService.updateEmployeeEntity(employee, basicInfo);

					// Override updated_by with HR Employee ID
					employee.setUpdated_by(hrEmployeeId);
				} else {
					// INSERT MODE: Create new employee
					employee = entityPreparationService.prepareEmployeeEntity(basicInfo);
					employee.setCreated_by(hrEmployeeId);
					// Set app status to "Incompleted" when generating temp ID
					EmployeeCheckListStatus incompletedStatus = employeeCheckListStatusRepository
							.findByCheck_app_status_name("Incompleted")
							.orElseThrow(() -> new ResourceNotFoundException(
									"EmployeeCheckListStatus with name 'Incompleted' not found"));
					employee.setEmp_check_list_status_id(incompletedStatus);
					logger.info("➕ INSERT MODE: Creating new employee with temp_payroll_id: {} (app status set to 'Incompleted')", tempPayrollIdFromFrontend);
				}

				// Use the provided tempPayrollId
				finalTempPayrollId = tempPayrollIdFromFrontend;
			} else {
				// tempPayrollId NOT found in SkillTestDetails - throw error
				throw new ResourceNotFoundException(
						"tempPayrollId '" + tempPayrollIdFromFrontend +
								"' not found in SkillTestDetails table. Please provide a valid tempPayrollId from SkillTestDetails.");
			}
		} else {
			// Case 2: tempPayrollId is NOT provided from frontend
			logger.info("tempPayrollId NOT provided from frontend. Checking aadhar OR phone in SkillTestDetails, Employee, and EmpDetails tables...");

			// Check if EITHER aadharNum OR phoneNumber exists in ANY table:
			// 1. SkillTestDetails table (has both aadhaar_no and contact_number)
			// 2. EmpDetails table (has adhaar_no field - Aadhaar number is stored here)
			// 3. Employee table (has primary_mobile_no field - Phone number is stored here)
			// If ANY ONE matches, cannot generate new tempPayrollId

			// Check 1: Aadhaar number in SkillTestDetails table
			Optional<com.employee.entity.SkillTestDetails> existingByAadhaarInSkillTest = skillTestDetailsRepository
					.findByAadhaarNo(aadharNum);

			// Check 2: Aadhaar number in EmpDetails table
			// Note: Aadhaar number is stored in EmpDetails.adhaar_no (NOT in Employee table)
			Optional<EmpDetails> existingByAadhaarInEmployee = empDetailsRepository.findByAdhaar_no(aadharNum);

			// Check 3: Phone number in SkillTestDetails table
			Optional<com.employee.entity.SkillTestDetails> existingByPhoneInSkillTest = skillTestDetailsRepository
					.findByContactNumber(phoneNumber);

			// Check 4: Phone number in Employee table
			// Note: Primary phone number is stored in Employee.primary_mobile_no (NOT in EmpDetails table)
			Optional<Employee> existingByPhoneInEmployee = employeeRepository.findByPrimary_mobile_no(phoneNumber);

			// Validation: If Aadhaar exists in SkillTestDetails
			if (existingByAadhaarInSkillTest.isPresent()) {
				String existingTempPayrollId = existingByAadhaarInSkillTest.get().getTempPayrollId();
				Long existingPhone = existingByAadhaarInSkillTest.get().getContact_number();
				throw new ResourceNotFoundException(
						"Employee with Aadhaar number '" + aadharNum +
								"' already exists in SkillTestDetails table with tempPayrollId: '" +
								existingTempPayrollId +
								"' and phone number: '" + existingPhone +
								"'. Cannot generate new tempPayrollId. Please use the existing tempPayrollId from SkillTestDetails.");
			}

			// Validation: If Aadhaar exists in EmpDetails table
			// EmpDetails is linked to Employee via emp_id, so we get the Employee to check tempPayrollId
			if (existingByAadhaarInEmployee.isPresent()) {
				EmpDetails empDetails = existingByAadhaarInEmployee.get();
				Employee existingEmp = empDetails.getEmployee_id();
				String existingTempPayrollId = existingEmp != null ? existingEmp.getTempPayrollId() : "N/A";
				int existingEmpId = existingEmp != null ? existingEmp.getEmp_id() : 0;
				throw new ResourceNotFoundException(
						"Employee with Aadhaar number '" + aadharNum +
								"' already exists in EmpDetails table (linked to Employee emp_id: " + existingEmpId +
								") with tempPayrollId: '" + existingTempPayrollId +
								"'. Cannot generate new tempPayrollId.");
			}

			// Validation: If Phone exists in SkillTestDetails
			if (existingByPhoneInSkillTest.isPresent()) {
				String existingTempPayrollId = existingByPhoneInSkillTest.get().getTempPayrollId();
				String existingAadhaar = existingByPhoneInSkillTest.get().getAadhaar_no();
				throw new ResourceNotFoundException(
						"Employee with phone number '" + phoneNumber +
								"' already exists in SkillTestDetails table with tempPayrollId: '" +
								existingTempPayrollId +
								"' and Aadhaar number: '" + existingAadhaar +
								"'. Cannot generate new tempPayrollId. Please use the existing tempPayrollId from SkillTestDetails.");
			}

			// Validation: If Phone exists in Employee table
			if (existingByPhoneInEmployee.isPresent()) {
				Employee existingEmp = existingByPhoneInEmployee.get();
				String existingTempPayrollId = existingEmp.getTempPayrollId();
				int existingEmpId = existingEmp.getEmp_id();
				throw new ResourceNotFoundException(
						"Employee with phone number '" + phoneNumber +
								"' already exists in Employee table (emp_id: " + existingEmpId +
								") with tempPayrollId: '" + existingTempPayrollId +
								"'. Cannot generate new tempPayrollId.");
			}

			// Employee NOT found in any table - generate new tempPayrollId
			logger.info("Employee NOT found in SkillTestDetails, Employee, or EmpDetails tables. Generating new tempPayrollId...");

			// Step 7: Find max tempPayrollId in BOTH SkillTestDetails and Employee tables
			String maxInSkillTest = skillTestDetailsRepository.findMaxTempPayrollIdByKey(baseKey + "%");
			String maxInEmployee = employeeRepository.findMaxTempPayrollIdByKey(baseKey + "%");

			logger.info("Max tempPayrollId in SkillTestDetails: {}", maxInSkillTest);
			logger.info("Max tempPayrollId in Employee: {}", maxInEmployee);

			// Step 8: Find the highest number from both tables
			int maxValue = 0;

			if (maxInSkillTest != null) {
				try {
					String numberPart = maxInSkillTest.substring(baseKey.length());
					int value = Integer.parseInt(numberPart);
					if (value > maxValue) {
						maxValue = value;
					}
				} catch (NumberFormatException e) {
					logger.warn("Could not parse number part from SkillTestDetails: {}", maxInSkillTest);
				}
			}

			if (maxInEmployee != null) {
				try {
					String numberPart = maxInEmployee.substring(baseKey.length());
					int value = Integer.parseInt(numberPart);
					if (value > maxValue) {
						maxValue = value;
					}
				} catch (NumberFormatException e) {
					logger.warn("Could not parse number part from Employee: {}", maxInEmployee);
				}
			}

			// Step 9: Generate next number
			int nextValue = maxValue + 1;
			String paddedValue = String.format("%04d", nextValue); // 4-digit padding
			finalTempPayrollId = baseKey + paddedValue; // e.g., "TEMP10620001"

			logger.info("Generated new tempPayrollId: {} (next value: {})", finalTempPayrollId, nextValue);

			// INSERT MODE: Create new employee
			employee = entityPreparationService.prepareEmployeeEntity(basicInfo);
			employee.setCreated_by(hrEmployeeId);
			// Set app status to "Incompleted" when generating temp ID
			EmployeeCheckListStatus incompletedStatus = employeeCheckListStatusRepository
					.findByCheck_app_status_name("Incompleted")
					.orElseThrow(() -> new ResourceNotFoundException(
							"EmployeeCheckListStatus with name 'Incompleted' not found"));
			employee.setEmp_check_list_status_id(incompletedStatus);
			logger.info("➕ INSERT MODE: Creating new employee with generated temp_payroll_id: {} (app status set to 'Incompleted')", finalTempPayrollId);
		}

		// Step 10: Set tempPayrollId in Employee (for both insert and update)
		employee.setTempPayrollId(finalTempPayrollId);

		// Step 11: Save Employee (INSERT or UPDATE)
		employee = employeeRepository.save(employee);

		// Get the employee ID (auto-generated for new, existing for update)
		Integer employeeId = employee.getEmp_id();

		// Step 12: Prepare and save EmpDetails with email validation
		// Note: AddressInfoDTO is null here since we only have BasicInfoDTO
		EmpDetails empDetails = entityPreparationService.prepareEmpDetailsEntity(basicInfo, null, employee);

		if (isUpdate) {
			// UPDATE MODE: Check if email already exists
			// First, try to find by emp_id
			Optional<EmpDetails> existingDetails = empDetailsRepository.findById(employeeId);

			if (existingDetails.isPresent()) {
				// Update existing record - copy all fields from new to existing
				EmpDetails existing = existingDetails.get();
				entityPreparationService.updateEmpDetailsFields(existing, empDetails);
				empDetailsRepository.save(existing);
				logger.info("Updated existing EmpDetails for employee (emp_id: {})", employeeId);
			} else {
				// Not found by emp_id - check by email if email is provided
				if (empDetails.getPersonal_email() != null && !empDetails.getPersonal_email().trim().isEmpty()) {
					Optional<EmpDetails> existingByEmail = empDetailsRepository
							.findByPersonal_email(empDetails.getPersonal_email().trim());

					if (existingByEmail.isPresent()) {
						// Email already exists - update that record (preserve email, update other fields)
						EmpDetails existing = existingByEmail.get();
						// Update all fields except email (preserve existing email to avoid unique constraint violation)
						entityPreparationService.updateEmpDetailsFieldsExceptEmail(existing, empDetails);
						// Update employee_id to point to current employee
						existing.setEmployee_id(employee);
						empDetailsRepository.save(existing);
						logger.info("Updated existing EmpDetails found by email for employee (emp_id: {}), email: {}",
								employeeId, empDetails.getPersonal_email());
					} else {
						// Email doesn't exist - create new record
						empDetailsRepository.save(empDetails);
						logger.info("Created new EmpDetails for employee (emp_id: {})", employeeId);
					}
				} else {
					// No email provided - create new record
					empDetailsRepository.save(empDetails);
					logger.info("Created new EmpDetails for employee (emp_id: {})", employeeId);
				}
			}
		} else {
			// INSERT MODE: Check if email already exists before creating
			if (empDetails.getPersonal_email() != null && !empDetails.getPersonal_email().trim().isEmpty()) {
				Optional<EmpDetails> existingByEmail = empDetailsRepository
						.findByPersonal_email(empDetails.getPersonal_email().trim());

				if (existingByEmail.isPresent()) {
					// Email already exists - update that record (preserve email, update other fields)
					EmpDetails existing = existingByEmail.get();
					// Update all fields except email (preserve existing email to avoid unique constraint violation)
					entityPreparationService.updateEmpDetailsFieldsExceptEmail(existing, empDetails);
					// Update employee_id to point to current employee
					existing.setEmployee_id(employee);
					empDetailsRepository.save(existing);
					logger.info("Updated existing EmpDetails found by email during INSERT for employee (emp_id: {}), email: {}",
							employeeId, empDetails.getPersonal_email());
				} else {
					// Email doesn't exist - create new record
					empDetailsRepository.save(empDetails);
					logger.info("Created new EmpDetails for employee (emp_id: {})", employeeId);
				}
			} else {
				// No email provided - create new record
				empDetailsRepository.save(empDetails);
				logger.info("Created new EmpDetails for employee (emp_id: {})", employeeId);
			}
		}

		if (isUpdate) {
			logger.info("✅ Successfully UPDATED employee (emp_id: {}) with tempPayrollId '{}'. Updated by HR Employee (emp_id: {})",
					employeeId, finalTempPayrollId, hrEmployeeId);
		} else {
			logger.info("✅ Successfully created NEW employee (emp_id: {}) with tempPayrollId '{}'. Created by HR Employee (emp_id: {})",
					employeeId, finalTempPayrollId, hrEmployeeId);
		}

		// Return response DTO with both tempPayrollId and employee ID
		TempPayrollIdResponseDTO response = new TempPayrollIdResponseDTO();
		response.setTempPayrollId(finalTempPayrollId);
		response.setEmployeeId(employeeId);
		response.setMessage(isUpdate ? "Employee updated successfully with Temp Payroll ID"
				: "New employee created successfully with Temp Payroll ID");
		response.setBasicInfo(basicInfo); // Include posted BasicInfoDTO in response

		return response;
	}

	/**
	 * Save all remaining tabs for an employee (after BasicInfo is saved)
	 * 
	 * This method is used in Scenario 2:
	 * 1. BasicInfoDTO is saved first → employeeId is generated
	 * 2. tempPayrollId is generated in Employee table
	 * 3. This method saves all remaining tabs using tempPayrollId
	 * 
	 * Flow:
	 * 1. Find Employee by tempPayrollId
	 * 2. Save Address Info (2 records: Current + Permanent)
	 * 3. Save Family Info (N records: Father, Mother, etc.)
	 * 4. Save Previous Employer Info (N records)
	 * 5. Save Qualification (N records)
	 * 6. Save Documents (N records)
	 * 7. Update Category Info (updates Employee table)
	 * 8. Save Bank Info (1-2 records: Personal + Salary)
	 * 9. Save Agreement Info (updates Employee + Cheque Details)
	 * 
	 * All in ONE transaction - if any fails, all rollback
	 * 
	 * @param tempPayrollId The temp_payroll_id generated in Employee table
	 * @param remainingTabs DTO containing all remaining tab data (without basicInfo)
	 * @return Response with save status and counts
	 */
	@Transactional
	public RemainingTabsResponseDTO saveRemainingTabs(String tempPayrollId, RemainingTabsDTO remainingTabs) {

		logger.info("Saving remaining tabs for tempPayrollId: {}", tempPayrollId);

		// Validate remaining tabs data using validation service
		// Create a partial EmployeeOnboardingDTO with remaining tabs for validation
		if (remainingTabs != null) {
			try {
				EmployeeOnboardingDTO partialOnboardingDTO = new EmployeeOnboardingDTO();
				partialOnboardingDTO.setAddressInfo(remainingTabs.getAddressInfo());
				partialOnboardingDTO.setFamilyInfo(remainingTabs.getFamilyInfo());
				partialOnboardingDTO.setPreviousEmployerInfo(remainingTabs.getPreviousEmployerInfo());
				partialOnboardingDTO.setQualification(remainingTabs.getQualification());
				partialOnboardingDTO.setDocuments(remainingTabs.getDocuments());
				partialOnboardingDTO.setCategoryInfo(remainingTabs.getCategoryInfo());
				partialOnboardingDTO.setBankInfo(remainingTabs.getBankInfo());
				partialOnboardingDTO.setAgreementInfo(remainingTabs.getAgreementInfo());
				// Perform pre-flight checks on remaining tabs data
				employeeValidationService.performPreFlightChecks(partialOnboardingDTO);
			} catch (Exception e) {
				logger.error("❌ ERROR: Remaining tabs validation failed in saveRemainingTabs. Error: {}",
						e.getMessage(), e);
				throw e;
			}
		}

		// Step 1: Find Employee by temp_payroll_id
		Employee employee = employeeRepository.findByTempPayrollId(tempPayrollId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Employee not found with temp_payroll_id: " + tempPayrollId));

		int empId = employee.getEmp_id();
		logger.info("Found employee with emp_id: {} and tempPayrollId: {}", empId, tempPayrollId);

		// Step 1.5: Set app status to "Pending at DO" (only set here, not in generate temp ID method)
		// This is the ONLY place where app status should be set during onboarding
		EmployeeCheckListStatus pendingAtDOStatus = employeeCheckListStatusRepository
				.findByCheck_app_status_name("Pending at DO")
				.orElseThrow(() -> new ResourceNotFoundException(
						"EmployeeCheckListStatus with name 'Pending at DO' not found"));
		
		employee.setEmp_check_list_status_id(pendingAtDOStatus);
		employeeRepository.save(employee); // Save the status update
		logger.info("Set app status to 'Pending at DO' (ID: {}) for employee (emp_id: {}) in remaining tabs method", 
				pendingAtDOStatus.getEmp_app_status_id(), empId);

		// Counters for response
		int addressCount = 0;
		int familyCount = 0;
		int experienceCount = 0;
		int qualificationCount = 0;
		int documentCount = 0;
		int bankCount = 0;

		// Step 2: Save Address Info (CHILD - 2 records)
		if (remainingTabs.getAddressInfo() != null) {
			List<EmpaddressInfo> addressEntities = entityPreparationService.prepareAddressEntities(
					remainingTabs.getAddressInfo(), employee);

			entityPreparationService.updateOrCreateAddressEntities(addressEntities, employee, remainingTabs.getAddressInfo());
			addressCount = addressEntities.size();
			logger.info("✅ Saved {} address records for emp_id: {}", addressCount, empId);
		}

		// Step 3: Save Family Info (CHILD - N records)
		if (remainingTabs.getFamilyInfo() != null) {
			List<EmpFamilyDetails> familyEntities = entityPreparationService.prepareFamilyEntities(
					remainingTabs.getFamilyInfo(), employee);

			entityPreparationService.updateOrCreateFamilyEntities(familyEntities, employee);
			familyCount = familyEntities.size();
			logger.info("✅ Saved {} family member records for emp_id: {}", familyCount, empId);
		}

		// Step 4: Save Previous Employer Info (CHILD - N records)
		if (remainingTabs.getPreviousEmployerInfo() != null) {
			List<EmpExperienceDetails> experienceEntities = entityPreparationService.prepareExperienceEntities(
					remainingTabs.getPreviousEmployerInfo(), employee);

			entityPreparationService.updateOrCreateExperienceEntities(experienceEntities, employee);
			experienceCount = experienceEntities.size();
			logger.info("✅ Saved {} experience records for emp_id: {}", experienceCount, empId);
		}

		// Step 5: Save Qualification (CHILD - N records)
		if (remainingTabs.getQualification() != null) {
			List<EmpQualification> qualificationEntities = entityPreparationService.prepareQualificationEntities(
					remainingTabs.getQualification(), employee);

			entityPreparationService.updateOrCreateQualificationEntities(qualificationEntities, employee);
			qualificationCount = qualificationEntities.size();
			logger.info("✅ Saved {} qualification records for emp_id: {}", qualificationCount, empId);
		}

		// Step 6: Save Documents (CHILD - N records)
		if (remainingTabs.getDocuments() != null) {
			List<EmpDocuments> documentEntities = entityPreparationService.prepareDocumentEntities(
					remainingTabs.getDocuments(), employee);

			entityPreparationService.updateOrCreateDocumentEntities(documentEntities, employee);
			documentCount = documentEntities.size();
			logger.info("✅ Saved {} document records for emp_id: {}", documentCount, empId);
		}

		// Step 7: Update Category Info (Updates Employee table)
		if (remainingTabs.getCategoryInfo() != null) {
			entityPreparationService.prepareCategoryInfoUpdates(remainingTabs.getCategoryInfo(), employee);
			employeeRepository.save(employee); // Update Employee table
			logger.info("✅ Updated category info for emp_id: {}", empId);
		}

		// Step 8: Save Bank Info (CHILD - 1-2 records)
		if (remainingTabs.getBankInfo() != null) {
			List<BankDetails> bankEntities = entityPreparationService.prepareBankEntities(
					remainingTabs.getBankInfo(), employee);

			entityPreparationService.updateOrCreateBankEntities(bankEntities, employee);
			bankCount = bankEntities.size();
			logger.info("✅ Saved {} bank account records for emp_id: {}", bankCount, empId);
		}

		// Step 9: Save Agreement Info (Updates Employee + Cheque Details)
		if (remainingTabs.getAgreementInfo() != null) {
			entityPreparationService.saveAgreementInfo(remainingTabs.getAgreementInfo(), employee);
			employeeRepository.save(employee); // Save agreement fields in Employee
			logger.info("✅ Saved agreement info for emp_id: {}", empId);
		}

		// Step 10: Return Response
		RemainingTabsResponseDTO response = new RemainingTabsResponseDTO();
		response.setMessage("All remaining tabs saved successfully");
		response.setEmployeeId(empId);
		response.setTempPayrollId(tempPayrollId);
		response.setAddressCount(addressCount);
		response.setFamilyCount(familyCount);
		response.setExperienceCount(experienceCount);
		response.setQualificationCount(qualificationCount);
		response.setDocumentCount(documentCount);
		response.setBankCount(bankCount);
		response.setRemainingTabs(remainingTabs); // Include posted RemainingTabsDTO in response

		logger.info("✅ Successfully saved all remaining tabs for emp_id: {} with tempPayrollId: {}", empId, tempPayrollId);
		return response;
	}
}

