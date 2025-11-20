package com.employee.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import com.employee.dto.AddressInfoDTO;
import com.employee.dto.AgreementInfoDTO;
import com.employee.dto.BankInfoDTO;
import com.employee.dto.BasicInfoDTO;
import com.employee.dto.CategoryInfoDTO;
import com.employee.dto.DocumentDTO;
import com.employee.dto.EmployeeOnboardingDTO;
import com.employee.dto.FamilyInfoDTO;
import com.employee.dto.PreviousEmployerInfoDTO;
import com.employee.dto.QualificationDTO;
import com.employee.dto.RemainingTabsDTO;
import com.employee.dto.RemainingTabsResponseDTO;
import com.employee.dto.TempPayrollIdResponseDTO;
import com.employee.entity.BankDetails;
import com.employee.entity.EmpChequeDetails;
import com.employee.entity.EmpaddressInfo;
import com.employee.entity.EmpDetails;
import com.employee.entity.EmpDocuments;
import com.employee.entity.EmpExperienceDetails;
import com.employee.entity.EmpFamilyDetails;
import com.employee.entity.EmpPfDetails;
import com.employee.entity.EmpQualification;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.Campus;
import com.employee.exception.ResourceNotFoundException;
import com.employee.repository.BloodGroupRepository;
import com.employee.repository.CampusRepository;
import com.employee.repository.CasteRepository;
import com.employee.repository.CategoryRepository;
import com.employee.repository.CityRepository;
import com.employee.repository.CountryRepository;
import com.employee.repository.DepartmentRepository;
import com.employee.repository.DesignationRepository;
import com.employee.repository.DistrictRepository;
import com.employee.repository.EmpaddressInfoRepository;
import com.employee.repository.EmpChequeDetailsRepository;
import com.employee.repository.EmpDetailsRepository;
import com.employee.repository.EmpDocTypeRepository;
import com.employee.repository.EmpDocumentsRepository;
import com.employee.repository.EmpExperienceDetailsRepository;
import com.employee.repository.EmpFamilyDetailsRepository;
import com.employee.repository.EmpPfDetailsRepository;
import com.employee.repository.EmpQualificationRepository;
import com.employee.repository.EmpSubjectRepository;
import com.employee.repository.EmpPaymentTypeRepository;
import com.employee.repository.EmployeeCheckListStatusRepository;
import com.employee.repository.EmployeeRepository;
import com.employee.repository.EmployeeTypeRepository;
import com.employee.repository.GenderRepository;
import com.employee.repository.JoiningAsRepository;
import com.employee.repository.MaritalStatusRepository;
import com.employee.repository.ModeOfHiringRepository;
import com.employee.repository.QualificationDegreeRepository;
import com.employee.repository.QualificationRepository;
import com.employee.repository.RelationRepository;
import com.employee.repository.RelegionRepository;
import com.employee.repository.SkillTestDetailsRepository;
import com.employee.repository.StateRepository;
import com.employee.repository.WorkingModeRepository;
import com.employee.repository.BankDetailsRepository;
import com.employee.repository.OrgBankRepository;
import com.employee.repository.OrgBankBranchRepository;
import com.employee.repository.SubjectRepository;
import com.employee.entity.EmpSubject;
import com.employee.entity.EmpPaymentType;
import com.employee.entity.OrgBank;
import com.employee.entity.OrgBankBranch;

@Service
@Transactional
public class EmployeeService {

       private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

       @Autowired
       private EmployeeRepository employeeRepository;
       @Autowired
       private EmpDetailsRepository empDetailsRepository;
       @Autowired
       private EmpPfDetailsRepository empPfDetailsRepository;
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
       private DepartmentRepository departmentRepository;
       @Autowired
       private GenderRepository genderRepository;
       @Autowired
       private BloodGroupRepository bloodGroupRepository;
       @Autowired
       private CasteRepository casteRepository;
       @Autowired
       private RelegionRepository relegionRepository;
       @Autowired
       private CategoryRepository categoryRepository;
       @Autowired
       private DesignationRepository designationRepository;
       @Autowired
       private EmployeeTypeRepository employeeTypeRepository;
       @Autowired
       private QualificationRepository qualificationRepository;
       @Autowired
       private QualificationDegreeRepository qualificationDegreeRepository;
       @Autowired
       private WorkingModeRepository workingModeRepository;
       @Autowired
       private JoiningAsRepository joiningAsRepository;
       @Autowired
       private ModeOfHiringRepository modeOfHiringRepository;
       @Autowired
       private EmployeeCheckListStatusRepository employeeCheckListStatusRepository;
       @Autowired
       private MaritalStatusRepository maritalStatusRepository;
       @Autowired
       private CountryRepository countryRepository;
       @Autowired
       private StateRepository stateRepository;
       @Autowired
       private CityRepository cityRepository;
       @Autowired
       private DistrictRepository districtRepository;
       @Autowired
       private RelationRepository relationRepository;
       @Autowired
       private EmpDocTypeRepository empDocTypeRepository;
       @Autowired
       private EmpSubjectRepository empSubjectRepository;
       @Autowired
       private SubjectRepository subjectRepository;
       @Autowired
       private SkillTestDetailsRepository skillTestDetlRepository;
       @Autowired
       private CampusRepository campusRepository;
       @Autowired
       private EmpPaymentTypeRepository empPaymentTypeRepository;
       @Autowired
       private OrgBankRepository orgBankRepository;
       @Autowired
       private EmpChequeDetailsRepository empChequeDetailsRepository;
       @Autowired
       private OrgBankBranchRepository orgBankBranchRepository;
       @Autowired
       private SkillTestDetailsRepository skillTestDetailsRepository;
       @Autowired
       private ModelMapper modelMapper;
       @PersistenceContext
       private EntityManager entityManager;
       @Autowired
       private EmployeeValidationService employeeValidationService;
       @Autowired
       private EmployeeEntityPreparationService entityPreparationService;

       public EmployeeOnboardingDTO onboardEmployee(EmployeeOnboardingDTO onboardingDTO) {
              try {
                     employeeValidationService.validateOnboardingData(onboardingDTO);
                     employeeValidationService.performPreFlightChecks(onboardingDTO);
              } catch (Exception e) {
                     logger.error("❌ ERROR: Employee onboarding failed DURING VALIDATION. NO ID consumed. Error will be thrown before employee.save(). Root cause: {}",
                                   e.getMessage(), e);
                     throw e;
              }
              Employee employee = null;
              boolean isUpdate = false;
              // Check if employee already exists by temp_payroll_id
              if (onboardingDTO.getBasicInfo() != null &&
                            onboardingDTO.getBasicInfo().getTempPayrollId() != null &&
                            !onboardingDTO.getBasicInfo().getTempPayrollId().trim().isEmpty()) {
                     Optional<Employee> existingEmployee = employeeRepository.findByTempPayrollId(
                                   onboardingDTO.getBasicInfo().getTempPayrollId().trim());
                     if (existingEmployee.isPresent()) {
                            employee = existingEmployee.get();
                            isUpdate = true;
                            logger.info("🔄 UPDATE MODE: Employee with temp_payroll_id '{}' already exists (emp_id: {}). Updating existing employee and child tables.",
                                          onboardingDTO.getBasicInfo().getTempPayrollId(), employee.getEmp_id());

                            // Check if status is "Back to Campus" - update to "Pending at DO" and clear
                            // remarks

                            if (employee.getEmp_check_list_status_id() != null) {

                                   String currentStatus = employee.getEmp_check_list_status_id()
                                                 .getCheck_app_status_name();

                                   if ("Back to Campus".equals(currentStatus)) {

                                          EmployeeCheckListStatus pendingAtDOStatus = employeeCheckListStatusRepository
                                                        .findByCheck_app_status_name("Pending at DO")

                                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                                      "EmployeeCheckListStatus with name 'Pending at DO' not found"));

                                          employee.setEmp_check_list_status_id(pendingAtDOStatus);

                                          // Clear remarks when re-forwarding from "Back to Campus" to "Pending at DO"

                                          employee.setRemarks(null);

                                          logger.info("✅ Updated status from 'Back to Campus' to 'Pending at DO' and cleared remarks for employee (emp_id: {})",
                                                        employee.getEmp_id());

                                   }

                            }

                            // Note: We will UPDATE existing child entities instead of deleting them

                            // This preserves data integrity and avoids deletion issues

                     }

              }

              try {

                     if (!isUpdate) {

                            // INSERT MODE: Create new employee

                            employee = entityPreparationService.prepareEmployeeEntity(onboardingDTO.getBasicInfo());

                            logger.info("➕ INSERT MODE: Creating new employee with temp_payroll_id: {}",

                                          onboardingDTO.getBasicInfo() != null
                                                        ? onboardingDTO.getBasicInfo().getTempPayrollId()
                                                        : "N/A");

                     } else {

                            // UPDATE MODE: Update existing employee fields

                            entityPreparationService.updateEmployeeEntity(employee, onboardingDTO.getBasicInfo());

                            logger.info("🔄 UPDATE MODE: Updating existing employee (emp_id: {})",
                                          employee.getEmp_id());

                     }

                     // Only previous UAN and previous ESI numbers are stored at HR level (not
                     // current PF/ESI/UAN)

                     EmpPfDetails empPfDetails = entityPreparationService
                                   .prepareEmpPfDetailsEntity(onboardingDTO.getBasicInfo(), employee);

                     EmpDetails empDetails = entityPreparationService.prepareEmpDetailsEntity(
                                   onboardingDTO.getBasicInfo(), onboardingDTO.getAddressInfo(), employee);

                     List<EmpaddressInfo> addressEntities = entityPreparationService
                                   .prepareAddressEntities(onboardingDTO.getAddressInfo(), employee);

                     List<EmpFamilyDetails> familyEntities = entityPreparationService
                                   .prepareFamilyEntities(onboardingDTO.getFamilyInfo(), employee);

                     List<EmpExperienceDetails> experienceEntities = entityPreparationService
                                   .prepareExperienceEntities(onboardingDTO.getPreviousEmployerInfo(), employee);

                     List<EmpQualification> qualificationEntities = entityPreparationService
                                   .prepareQualificationEntities(onboardingDTO.getQualification(), employee);

                     List<EmpDocuments> documentEntities = entityPreparationService
                                   .prepareDocumentEntities(onboardingDTO.getDocuments(), employee);

                     List<BankDetails> bankEntities = entityPreparationService
                                   .prepareBankEntities(onboardingDTO.getBankInfo(), employee);

                     entityPreparationService.prepareCategoryInfoUpdates(onboardingDTO.getCategoryInfo(), employee);

                     employeeValidationService.validatePreparedEntities(employee, empDetails, empPfDetails,
                                   addressEntities, familyEntities,

                                   experienceEntities, qualificationEntities, documentEntities, bankEntities);

                     if (!isUpdate) {

                            // INSERT MODE: Save new employee (generates new emp_id)

                            employee = employeeRepository.save(employee);

                            logger.info("✅ Employee ID {} generated and consumed from sequence - proceeding with child entity saves",
                                          employee.getEmp_id());

                     } else {

                            // UPDATE MODE: Save existing employee (emp_id already exists)

                            employee = employeeRepository.save(employee);

                            logger.info("✅ Employee ID {} updated - proceeding with child entity saves",
                                          employee.getEmp_id());

                     }

                     // Only previous UAN and previous ESI numbers are stored (not current
                     // PF/ESI/UAN)

                     if (empPfDetails != null) {

                            empPfDetails.setEmployee_id(employee);

                            // Update existing or create new

                            if (isUpdate) {

                                   Optional<EmpPfDetails> existingPfDetails = empPfDetailsRepository
                                                 .findByEmployeeId(employee.getEmp_id());

                                   if (existingPfDetails.isPresent()) {

                                          // Update existing record

                                          EmpPfDetails existing = existingPfDetails.get();

                                          existing.setPre_uan_no(empPfDetails.getPre_uan_no());

                                          existing.setPre_esi_no(empPfDetails.getPre_esi_no());

                                          existing.setIs_active(empPfDetails.getIs_active());

                                          empPfDetailsRepository.save(existing);

                                          logger.info("Updated existing EmpPfDetails for employee (emp_id: {})",
                                                        employee.getEmp_id());

                                   } else {

                                          // Create new record

                                          empPfDetailsRepository.save(empPfDetails);

                                          logger.info("Created new EmpPfDetails for employee (emp_id: {})",
                                                        employee.getEmp_id());

                                   }

                            } else {

                                   // INSERT MODE: Create new

                                   empPfDetailsRepository.save(empPfDetails);

                            }

                     }

                     // Update or create EmpDetails

                     empDetails.setEmployee_id(employee);

                     if (isUpdate) {

                            // First, try to find by emp_id

                            Optional<EmpDetails> existingDetails = empDetailsRepository.findById(employee.getEmp_id());

                            if (existingDetails.isPresent()) {

                                   // Update existing record - copy all fields from new to existing

                                   EmpDetails existing = existingDetails.get();

                                   entityPreparationService.updateEmpDetailsFields(existing, empDetails);

                                   empDetailsRepository.save(existing);

                                   logger.info("Updated existing EmpDetails for employee (emp_id: {})",
                                                 employee.getEmp_id());

                            } else {

                                   // Not found by emp_id - check by email if email is provided

                                   if (empDetails.getPersonal_email() != null
                                                 && !empDetails.getPersonal_email().trim().isEmpty()) {

                                          Optional<EmpDetails> existingByEmail = empDetailsRepository
                                                        .findByPersonal_email(empDetails.getPersonal_email().trim());

                                          if (existingByEmail.isPresent()) {

                                                 // Email already exists - update that record (preserve email, update
                                                 // other fields)

                                                 EmpDetails existing = existingByEmail.get();

                                                 // Update all fields except email (preserve existing email to avoid
                                                 // unique constraint violation)

                                                 entityPreparationService.updateEmpDetailsFieldsExceptEmail(existing,
                                                               empDetails);

                                                 // Update employee_id to point to current employee

                                                 existing.setEmployee_id(employee);

                                                 empDetailsRepository.save(existing);

                                                 logger.info("Updated existing EmpDetails found by email for employee (emp_id: {}), email: {}",

                                                               employee.getEmp_id(), empDetails.getPersonal_email());

                                          } else {

                                                 // Email doesn't exist - create new record

                                                 empDetailsRepository.save(empDetails);

                                                 logger.info("Created new EmpDetails for employee (emp_id: {})",
                                                               employee.getEmp_id());

                                          }

                                   } else {

                                          // No email provided - create new record

                                          empDetailsRepository.save(empDetails);

                                          logger.info("Created new EmpDetails for employee (emp_id: {})",
                                                        employee.getEmp_id());

                                   }

                            }

                     } else {

                            // INSERT MODE: Check if email already exists before creating

                            if (empDetails.getPersonal_email() != null
                                          && !empDetails.getPersonal_email().trim().isEmpty()) {

                                   Optional<EmpDetails> existingByEmail = empDetailsRepository
                                                 .findByPersonal_email(empDetails.getPersonal_email().trim());

                                   if (existingByEmail.isPresent()) {

                                          // Email already exists - update that record (preserve email, update other
                                          // fields)

                                          EmpDetails existing = existingByEmail.get();

                                          // Update all fields except email (preserve existing email to avoid unique
                                          // constraint violation)

                                          entityPreparationService.updateEmpDetailsFieldsExceptEmail(existing,
                                                        empDetails);

                                          // Update employee_id to point to current employee

                                          existing.setEmployee_id(employee);

                                          empDetailsRepository.save(existing);

                                          logger.info("Updated existing EmpDetails found by email during INSERT for employee (emp_id: {}), email: {}",

                                                        employee.getEmp_id(), empDetails.getPersonal_email());

                                   } else {

                                          // Email doesn't exist - create new record

                                          empDetailsRepository.save(empDetails);

                                          logger.info("Created new EmpDetails for employee (emp_id: {})",
                                                        employee.getEmp_id());

                                   }

                            } else {

                                   // No email provided - create new record

                                   empDetailsRepository.save(empDetails);

                                   logger.info("Created new EmpDetails for employee (emp_id: {})",
                                                 employee.getEmp_id());

                            }

                     }

                     // Update or create list entities (UPDATE mode: overwrite existing, INSERT mode:
                     // create new)

                     if (isUpdate) {

                            // UPDATE MODE: Overwrite existing records

                            entityPreparationService.updateOrCreateAddressEntities(addressEntities, employee,
                                          onboardingDTO.getAddressInfo());

                            entityPreparationService.updateOrCreateFamilyEntities(familyEntities, employee);

                            entityPreparationService.updateOrCreateExperienceEntities(experienceEntities, employee);

                            entityPreparationService.updateOrCreateQualificationEntities(qualificationEntities,
                                          employee);

                            entityPreparationService.updateOrCreateDocumentEntities(documentEntities, employee);

                            entityPreparationService.updateOrCreateBankEntities(bankEntities, employee);

                     } else {

                            // INSERT MODE: Create new records

                            for (EmpaddressInfo addr : addressEntities) {

                                   addr.setEmp_id(employee);

                                   addr.setIs_active(1);

                                   empaddressInfoRepository.save(addr);

                            }

                            for (EmpFamilyDetails family : familyEntities) {

                                   family.setEmp_id(employee);

                                   family.setIs_active(1);

                                   empFamilyDetailsRepository.save(family);

                            }

                            for (EmpExperienceDetails exp : experienceEntities) {

                                   try {

                                          exp.setEmployee_id(employee);

                                          exp.setIs_active(1);

                                          empExperienceDetailsRepository.save(exp);

                                   } catch (Exception e) {

                                          logger.error("❌ CRITICAL: Failed to save EmpExperienceDetails. Employee ID {} was already consumed. Company: {}, Error: {}",

                                                        employee.getEmp_id(), exp.getPre_organigation_name(),
                                                        e.getMessage(), e);

                                          throw new ResourceNotFoundException(
                                                        "Failed to save Experience Details for company: " +

                                                                      (exp.getPre_organigation_name() != null
                                                                                    ? exp.getPre_organigation_name()
                                                                                    : "Unknown")
                                                                      +

                                                                      ". Error: " + e.getMessage()
                                                                      + ". Note: Employee ID " + employee.getEmp_id()
                                                                      + " was already consumed.");

                                   }

                            }

                            for (EmpQualification qual : qualificationEntities) {

                                   qual.setEmp_id(employee);

                                   qual.setIs_active(1);

                                   empQualificationRepository.save(qual);

                            }

                            for (EmpDocuments doc : documentEntities) {

                                   doc.setEmp_id(employee);

                                   doc.setIs_active(1);

                                   empDocumentsRepository.save(doc);

                            }

                            for (BankDetails bank : bankEntities) {

                                   bank.setEmpId(employee);

                                   bank.setIsActive(1);

                                   bankDetailsRepository.save(bank);

                            }

                     }

                     // Save Family Group Photo as a document if provided

                     if (onboardingDTO.getFamilyInfo() != null
                                   && onboardingDTO.getFamilyInfo().getFamilyGroupPhotoPath() != null

                                   && !onboardingDTO.getFamilyInfo().getFamilyGroupPhotoPath().trim().isEmpty()) {

                            EmpDocuments familyPhotoDoc = entityPreparationService.createFamilyGroupPhotoDocument(
                                          onboardingDTO.getFamilyInfo().getFamilyGroupPhotoPath(), employee);

                            empDocumentsRepository.save(familyPhotoDoc);

                            logger.info("✅ Family Group Photo saved as document for Employee ID: {}",
                                          employee.getEmp_id());

                     }

                     if (onboardingDTO.getQualification() != null
                                   && onboardingDTO.getQualification().getQualifications() != null) {

                            // Note: Validation for isHighest already done in validateOnboardingData()

                            // Find the qualification marked as highest and update Employee.qualification_id

                            Integer highestQualificationId = null;

                            for (QualificationDTO.QualificationDetailsDTO qualDTO : onboardingDTO.getQualification()
                                          .getQualifications()) {

                                   if (Boolean.TRUE.equals(qualDTO.getIsHighest())) {

                                          highestQualificationId = qualDTO.getQualificationId();

                                          break;

                                   }

                            }

                            if (highestQualificationId != null) {

                                   employee.setQualification_id(qualificationRepository.findById(highestQualificationId)

                                                 .orElseThrow(() -> new ResourceNotFoundException(
                                                               "Qualification not found")));

                                   employeeRepository.save(employee);

                            }

                     }

                     // Handle EmpSubject - update existing or create new

                     if (onboardingDTO.getCategoryInfo() != null
                                   && onboardingDTO.getCategoryInfo().getSubjectId() != null

                                   && onboardingDTO.getCategoryInfo().getSubjectId() > 0

                                   && onboardingDTO.getCategoryInfo().getAgreedPeriodsPerWeek() != null) {

                            if (isUpdate) {

                                   // Update existing or create new

                                   int empId = employee.getEmp_id();

                                   List<EmpSubject> existingEmpSubjects = empSubjectRepository.findAll().stream()

                                                 .filter(es -> es.getEmp_id() != null
                                                               && es.getEmp_id().getEmp_id() == empId)

                                                 .collect(Collectors.toList());

                                   if (!existingEmpSubjects.isEmpty()) {

                                          // Update first existing record

                                          EmpSubject existing = existingEmpSubjects.get(0);

                                          existing.setSubject_id(subjectRepository
                                                        .findById(onboardingDTO.getCategoryInfo().getSubjectId())

                                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                                      "Subject not found with ID: "
                                                                                    + onboardingDTO.getCategoryInfo()
                                                                                                  .getSubjectId())));

                                          existing.setAgree_no_period(
                                                        onboardingDTO.getCategoryInfo().getAgreedPeriodsPerWeek());

                                          existing.setIs_active(1);

                                          empSubjectRepository.save(existing);

                                          logger.info("Updated existing EmpSubject for employee (emp_id: {})",
                                                        employee.getEmp_id());

                                          // Mark other existing records as inactive if there are multiple

                                          if (existingEmpSubjects.size() > 1) {

                                                 for (int i = 1; i < existingEmpSubjects.size(); i++) {

                                                        existingEmpSubjects.get(i).setIs_active(0);

                                                        empSubjectRepository.save(existingEmpSubjects.get(i));

                                                 }

                                                 logger.info("Marked {} additional EmpSubject records as inactive for employee (emp_id: {})",

                                                               existingEmpSubjects.size() - 1, employee.getEmp_id());

                                          }

                                   } else {

                                          // Create new record

                                          EmpSubject empSubject = new EmpSubject();

                                          empSubject.setEmp_id(employee);

                                          empSubject.setSubject_id(subjectRepository
                                                        .findById(onboardingDTO.getCategoryInfo().getSubjectId())

                                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                                      "Subject not found with ID: "
                                                                                    + onboardingDTO.getCategoryInfo()
                                                                                                  .getSubjectId())));

                                          empSubject.setAgree_no_period(
                                                        onboardingDTO.getCategoryInfo().getAgreedPeriodsPerWeek());

                                          empSubject.setClass_id(null);

                                          empSubject.setIs_active(1);

                                          empSubjectRepository.save(empSubject);

                                          logger.info("Created new EmpSubject for employee (emp_id: {})",
                                                        employee.getEmp_id());

                                   }

                            } else {

                                   // INSERT MODE: Create new

                                   EmpSubject empSubject = new EmpSubject();

                                   empSubject.setEmp_id(employee);

                                   empSubject.setSubject_id(subjectRepository
                                                 .findById(onboardingDTO.getCategoryInfo().getSubjectId())

                                                 .orElseThrow(() -> new ResourceNotFoundException(
                                                               "Subject not found with ID: " + onboardingDTO
                                                                             .getCategoryInfo().getSubjectId())));

                                   empSubject.setAgree_no_period(
                                                 onboardingDTO.getCategoryInfo().getAgreedPeriodsPerWeek());

                                   empSubject.setClass_id(null);

                                   empSubject.setIs_active(1);

                                   empSubjectRepository.save(empSubject);

                            }

                     }

                     employeeRepository.save(employee);

                     // Save Agreement Info and Cheque Details (after employee is saved to get
                     // emp_id)

                     entityPreparationService.saveAgreementInfo(onboardingDTO.getAgreementInfo(), employee);

                     // Save employee again to persist agreement fields

                     employeeRepository.save(employee);

                     if (onboardingDTO.getBasicInfo() != null) {

                            onboardingDTO.getBasicInfo().setEmpId(employee.getEmp_id());

                     }

                     return onboardingDTO;

              } catch (Exception e) {

                     if (employee != null && employee.getEmp_id() > 0) {

                            logger.error("❌ ERROR: Employee onboarding failed AFTER ID consumption. Employee ID {} was consumed but transaction rolled back. Root cause: {}",

                                          employee.getEmp_id(), e.getMessage(), e);

                     } else {

                            logger.error("❌ ERROR: Employee onboarding failed DURING PREPARATION. NO ID consumed. Error will be thrown before employee.save(). Root cause: {}",

                                          e.getMessage(), e);

                     }

                     throw e;

              }

       }

       // ============================================================================
       // PREPARATION METHODS: Create entities WITHOUT saving (to prevent ID
       // consumption)

       // ============================================================================

       /**
        * 
        * Prepare Employee entity WITHOUT saving (no ID consumed)
        * 
        * This allows validation before ID generation
        * 
        */

       Employee prepareEmployeeEntity(BasicInfoDTO basicInfo) {

              if (basicInfo == null) {

                     throw new ResourceNotFoundException("Basic Info is required");

              }

              Employee employee = new Employee();

              employee.setFirst_name(basicInfo.getFirstName());

              employee.setLast_name(basicInfo.getLastName());

              employee.setDate_of_join(basicInfo.getDateOfJoin());

              employee.setPrimary_mobile_no(basicInfo.getPrimaryMobileNo());

              // Email is not set to Employee entity - it goes to EmpDetails.personal_email
              // only

              employee.setEmail(null);

              // String username = (basicInfo.getFirstName() + "." +
              // basicInfo.getLastName()).toLowerCase();

              // if (username.length() > 50) {

              // username = username.substring(0, 50);

              // }

              // employee.setUser_name(username);

              // employee.setPassword("Temp@123");

              // employee.setPassout_year(0);

              if (basicInfo.getTotalExperience() != null) {

                     employee.setTotal_experience(basicInfo.getTotalExperience().doubleValue());

              }

              employee.setIs_active(1);

              employee.setStatus("ACTIVE");

              // Set tempPayrollId if provided (validated in validateOnboardingData)

              if (basicInfo.getTempPayrollId() != null && !basicInfo.getTempPayrollId().trim().isEmpty()) {

                     employee.setTempPayrollId(basicInfo.getTempPayrollId()); // <-- CORRECT

              }

              if (basicInfo.getCreatedBy() != null && basicInfo.getCreatedBy() > 0) {

                     employee.setCreated_by(basicInfo.getCreatedBy());

              } else {

                     employee.setCreated_by(1);

              }

              if (basicInfo.getCampusId() != null) {

                     employee.setCampus_id(campusRepository.findByCampusIdAndIsActive(basicInfo.getCampusId(), 1)

                                   .orElseThrow(() -> new ResourceNotFoundException(
                                                 "Active Campus not found with ID: " + basicInfo.getCampusId())));

              }

              if (basicInfo.getGenderId() != null) {

                     employee.setGender(genderRepository.findByIdAndIsActive(basicInfo.getGenderId(), 1)

                                   .orElseThrow(() -> new ResourceNotFoundException("Active Gender not found")));

              }

              if (basicInfo.getDesignationId() != null) {

                     employee.setDesignation(designationRepository.findByIdAndIsActive(basicInfo.getDesignationId(), 1)

                                   .orElseThrow(() -> new ResourceNotFoundException("Active Designation not found")));

              }

              if (basicInfo.getDepartmentId() != null) {

                     employee.setDepartment(departmentRepository.findByIdAndIsActive(basicInfo.getDepartmentId(), 1)

                                   .orElseThrow(() -> new ResourceNotFoundException("Active Department not found")));

              }

              if (basicInfo.getCategoryId() != null) {

                     employee.setCategory(categoryRepository.findByIdAndIsActive(basicInfo.getCategoryId(), 1)

                                   .orElseThrow(() -> new ResourceNotFoundException("Active Category not found")));

              }

              if (basicInfo.getEmpTypeId() != null) {

                     employee.setEmployee_type_id(employeeTypeRepository
                                   .findByIdAndIsActive(basicInfo.getEmpTypeId(), 1)

                                   .orElseThrow(() -> new ResourceNotFoundException("Active EmployeeType not found")));

              }

              if (basicInfo.getEmpWorkModeId() != null) {

                     employee.setWorkingMode_id(workingModeRepository
                                   .findByIdAndIsActive(basicInfo.getEmpWorkModeId(), 1)

                                   .orElseThrow(() -> new ResourceNotFoundException("Active WorkingMode not found")));

              }

              if (basicInfo.getJoinTypeId() != null) {

                     employee.setJoin_type_id(joiningAsRepository.findByIdAndIsActive(basicInfo.getJoinTypeId(), 1)

                                   .orElseThrow(() -> new ResourceNotFoundException("Active JoiningAs not found")));

                     // If joinTypeId = 3 (Replacement), replacedByEmpId is MANDATORY

                     if (basicInfo.getJoinTypeId() == 3) {

                            if (basicInfo.getReplacedByEmpId() == null || basicInfo.getReplacedByEmpId() <= 0) {

                                   throw new ResourceNotFoundException(

                                                 "replacedByEmpId is required when joinTypeId is 3 (Replacement). Please provide a valid replacement employee ID.");

                            }

                     }

                     if (basicInfo.getJoinTypeId() == 4) {

                            if (basicInfo.getContractStartDate() != null) {

                                   employee.setContract_start_date(basicInfo.getContractStartDate());

                            } else {

                                   employee.setContract_start_date(basicInfo.getDateOfJoin());

                            }

                            if (basicInfo.getContractEndDate() != null) {

                                   employee.setContract_end_date(basicInfo.getContractEndDate());

                            } else {

                                   java.sql.Date startDate = basicInfo.getContractStartDate() != null ?

                                                 basicInfo.getContractStartDate() : basicInfo.getDateOfJoin();

                                   long oneYearInMillis = 365L * 24 * 60 * 60 * 1000;

                                   java.util.Date endDateUtil = new java.util.Date(
                                                 startDate.getTime() + oneYearInMillis);

                                   employee.setContract_end_date(new java.sql.Date(endDateUtil.getTime()));

                            }

                     }

              }

              if (basicInfo.getModeOfHiringId() != null) {

                     employee.setModeOfHiring_id(modeOfHiringRepository
                                   .findByIdAndIsActive(basicInfo.getModeOfHiringId(), 1)

                                   .orElseThrow(() -> new ResourceNotFoundException("Active ModeOfHiring not found")));

              }

              // Note: qualification_id is NOT set from basicInfo - it will be set
              // automatically from qualification tab's highest qualification

              // See lines 287-302 where it's set based on isHighest flag

              // IMPORTANT: Set initial app status to "Pending at DO" when employee is
              // onboarded

              // This is the ONLY status that should be set during onboarding - no other
              // status is allowed

              // All new employees must start with "Pending at DO" status

              EmployeeCheckListStatus pendingAtDOStatus = employeeCheckListStatusRepository
                            .findByCheck_app_status_name("Pending at DO")

                            .orElseThrow(() -> new ResourceNotFoundException(
                                          "EmployeeCheckListStatus with name 'Pending at DO' not found"));

              employee.setEmp_check_list_status_id(pendingAtDOStatus);

              logger.info("Set initial app status to 'Pending at DO' (ID: {}) for new employee (emp_id: {}) - This is the only status allowed during onboarding",

                            pendingAtDOStatus.getEmp_app_status_id(), employee.getEmp_id());

              // Handle referenceEmpId - treat 0 as null (optional field)
              if (basicInfo.getReferenceEmpId() != null && basicInfo.getReferenceEmpId() > 0) {
                     employee.setEmployee_reference(
                                   employeeRepository.findByIdAndIs_active(basicInfo.getReferenceEmpId(), 1)

                                                 .orElseThrow(() -> new ResourceNotFoundException(
                                                               "Active Reference Employee not found with ID: "
                                                                             + basicInfo.getReferenceEmpId())));
              } else {
                     employee.setEmployee_reference(null);
              }

              // Handle hiredByEmpId - treat 0 as null (optional field)
              if (basicInfo.getHiredByEmpId() != null && basicInfo.getHiredByEmpId() > 0) {
                     employee.setEmployee_hired(employeeRepository.findByIdAndIs_active(basicInfo.getHiredByEmpId(), 1)

                                   .orElseThrow(() -> new ResourceNotFoundException(
                                                 "Active Hired By Employee not found with ID: "
                                                               + basicInfo.getHiredByEmpId())));
              } else {
                     employee.setEmployee_hired(null);
              }

              // Handle managerId - treat 0 as null (optional field)
              if (basicInfo.getManagerId() != null && basicInfo.getManagerId() > 0) {
                     employee.setEmployee_manager_id(employeeRepository
                                   .findByIdAndIs_active(basicInfo.getManagerId(), 1)

                                   .orElseThrow(() -> new ResourceNotFoundException(
                                                 "Active Manager not found with ID: " + basicInfo.getManagerId())));
              } else {
                     employee.setEmployee_manager_id(null);
              }

              // Handle reportingManagerId - treat 0 as null (optional field)
              if (basicInfo.getReportingManagerId() != null && basicInfo.getReportingManagerId() > 0) {
                     employee.setEmployee_reporting_id(
                                   employeeRepository.findByIdAndIs_active(basicInfo.getReportingManagerId(), 1)

                                                 .orElseThrow(() -> new ResourceNotFoundException(
                                                               "Active Reporting Manager not found with ID: "
                                                                             + basicInfo.getReportingManagerId())));
              } else {
                     employee.setEmployee_reporting_id(null);
              }

              // Handle replacedByEmpId - mandatory if joinTypeId = 3, optional otherwise

              // Only inactive employees (is_active = 0) can be used as replacement

              if (basicInfo.getJoinTypeId() != null && basicInfo.getJoinTypeId() == 3) {

                     // For joinTypeId = 3 (Replacement), replacedByEmpId is MANDATORY

                     if (basicInfo.getReplacedByEmpId() == null || basicInfo.getReplacedByEmpId() <= 0) {

                            throw new ResourceNotFoundException(

                                          "replacedByEmpId is required when joinTypeId is 3 (Replacement). Please provide a valid replacement employee ID.");

                     }

                     employee.setEmployee_replaceby_id(employeeRepository
                                   .findByIdAndIs_active(basicInfo.getReplacedByEmpId(), 0)

                                   .orElseThrow(() -> new ResourceNotFoundException(

                                                 "Inactive Replacement Employee not found with ID: "
                                                               + basicInfo.getReplacedByEmpId() +

                                                               ". Only inactive employees (is_active = 0) can be used as replacement when joinTypeId is 3 (Replacement).")));

              } else {

                     // For other join types, replacedByEmpId is optional

                     // Only inactive employees (is_active = 0) can be used as replacement

                     if (basicInfo.getReplacedByEmpId() != null && basicInfo.getReplacedByEmpId() > 0) {

                            employee.setEmployee_replaceby_id(
                                          employeeRepository.findByIdAndIs_active(basicInfo.getReplacedByEmpId(), 0)

                                                        .orElse(null));

                     } else {

                            employee.setEmployee_replaceby_id(null);

                     }

              }

              return employee;

       }

       List<BankDetails> prepareBankEntities(BankInfoDTO bankInfo, Employee employee) {

              List<BankDetails> bankList = new ArrayList<>();

              if (bankInfo == null)
                     return bankList;

              EmpPaymentType paymentType = null;

              if (bankInfo.getPaymentTypeId() != null && bankInfo.getPaymentTypeId() > 0) {

                     paymentType = empPaymentTypeRepository.findByIdAndIsActive(bankInfo.getPaymentTypeId(), 1)

                                   .orElseThrow(() -> new ResourceNotFoundException(
                                                 "Active Payment Type not found with ID: "
                                                               + bankInfo.getPaymentTypeId()));

              }

              if (bankInfo.getPersonalAccount() != null) {

                     BankDetails personalAccount = new BankDetails();

                     personalAccount.setEmpId(employee);

                     personalAccount.setAccType("PERSONAL");

                     personalAccount.setBankName(bankInfo.getPersonalAccount().getBankName());

                     // Bank branch is not required for personal accounts - leaving it null

                     personalAccount.setBankBranch(null);

                     personalAccount.setBankHolderName(bankInfo.getPersonalAccount().getAccountHolderName());

                     // Set payment type only if salary account is NOT provided
                     // If salary account exists, payment type should NOT be set for personal account
                     if (bankInfo.getSalaryAccount() == null) {
                            personalAccount.setEmpPaymentType(paymentType);
                     } else {
                            personalAccount.setEmpPaymentType(null);
                     }

                     if (bankInfo.getPersonalAccount().getAccountNo() != null) {

                            try {

                                   Long accNoLong = Long.parseLong(bankInfo.getPersonalAccount().getAccountNo());

                                   personalAccount.setAccNo(accNoLong);

                            } catch (NumberFormatException e) {

                                   throw new ResourceNotFoundException(
                                                 "Invalid account number format. Account number must be numeric.");

                            }

                     } else {

                            throw new ResourceNotFoundException("Account number is required (NOT NULL column)");

                     }

                     if (bankInfo.getPersonalAccount().getIfscCode() != null) {

                            personalAccount.setIfscCode(bankInfo.getPersonalAccount().getIfscCode());

                     } else {

                            throw new ResourceNotFoundException("IFSC Code is required (NOT NULL column)");

                     }

                     personalAccount.setNetPayable(null);

                     personalAccount.setIsActive(1);

                     bankList.add(personalAccount);

              }

              if (bankInfo.getSalaryAccount() != null) {

                     BankDetails salaryAccount = new BankDetails();

                     salaryAccount.setEmpId(employee);

                     salaryAccount.setAccType("SALARY");

                     if (bankInfo.getBankBranchId() != null && bankInfo.getBankBranchId() > 0) {

                            OrgBankBranch orgBankBranch = orgBankBranchRepository.findById(bankInfo.getBankBranchId())

                                          .orElseThrow(() -> new ResourceNotFoundException(
                                                        "Organization Bank Branch not found with ID: "
                                                                      + bankInfo.getBankBranchId()));

                            if (orgBankBranch.getBranch_name() != null
                                          && !orgBankBranch.getBranch_name().trim().isEmpty()) {

                                   salaryAccount.setBankBranch(orgBankBranch.getBranch_name());

                            }

                     }

                     salaryAccount.setEmpPaymentType(paymentType);

                     if (bankInfo.getBankId() != null && bankInfo.getBankId() > 0) {

                            OrgBank orgBank = orgBankRepository.findById(bankInfo.getBankId())

                                          .orElseThrow(() -> new ResourceNotFoundException(
                                                        "Organization Bank not found with ID: "
                                                                      + bankInfo.getBankId()));

                            if (orgBank.getBank_name() != null && !orgBank.getBank_name().trim().isEmpty()) {

                                   salaryAccount.setBankName(orgBank.getBank_name());

                            }

                            if (bankInfo.getSalaryAccount().getIfscCode() != null
                                          && !bankInfo.getSalaryAccount().getIfscCode().trim().isEmpty()) {

                                   salaryAccount.setIfscCode(bankInfo.getSalaryAccount().getIfscCode());

                            } else if (orgBank.getIfsc_code() != null && !orgBank.getIfsc_code().trim().isEmpty()) {

                                   salaryAccount.setIfscCode(orgBank.getIfsc_code());

                            } else {

                                   throw new ResourceNotFoundException(
                                                 "IFSC Code is required (NOT NULL column). Please provide IFSC code either in salary account or ensure it exists in Organization Bank.");

                            }

                     } else {

                            if (bankInfo.getSalaryAccount().getIfscCode() != null
                                          && !bankInfo.getSalaryAccount().getIfscCode().trim().isEmpty()) {

                                   salaryAccount.setIfscCode(bankInfo.getSalaryAccount().getIfscCode());

                            } else {

                                   throw new ResourceNotFoundException("IFSC Code is required (NOT NULL column)");

                            }

                     }

                     if (bankInfo.getSalaryAccount().getAccountHolderName() != null
                                   && !bankInfo.getSalaryAccount().getAccountHolderName().trim().isEmpty()) {

                            salaryAccount.setBankHolderName(bankInfo.getSalaryAccount().getAccountHolderName());

                     } else {

                            String employeeName = employee.getFirst_name() + " " + employee.getLast_name();

                            salaryAccount.setBankHolderName(employeeName.trim());

                     }

                     if (bankInfo.getSalaryAccount().getAccountNo() != null) {

                            try {

                                   Long accNoLong = Long.parseLong(bankInfo.getSalaryAccount().getAccountNo());

                                   salaryAccount.setAccNo(accNoLong);

                            } catch (NumberFormatException e) {

                                   throw new ResourceNotFoundException(
                                                 "Invalid account number format. Account number must be numeric.");

                            }

                     } else {

                            throw new ResourceNotFoundException("Account number is required (NOT NULL column)");

                     }

                     salaryAccount.setNetPayable(null);

                     salaryAccount.setIsActive(1);

                     bankList.add(salaryAccount);

              }

              return bankList;

       }
}