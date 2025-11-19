package com.employee.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.employee.dto.BasicInfoDTO;
import com.employee.dto.RemainingTabsDTO;
import com.employee.dto.RemainingTabsResponseDTO;
import com.employee.dto.TempPayrollIdResponseDTO;
import com.employee.service.EmployeeOnboardingService;

@RestController
@RequestMapping("/api/employee/onboarding")
public class EmployeeOnboardingController {

	@Autowired
	private EmployeeOnboardingService employeeOnboardingService;

	/**
	 * POST endpoint to create NEW employee and generate/validate temp_payroll_id
	 * 
	 * This endpoint creates a NEW employee from BasicInfoDTO and generates/validates temp_payroll_id.
	 * The hrEmployeeId parameter is the HR Employee ID (the recruiter creating the new employee).
	 * 
	 * Flow:
	 * 1. If tempPayrollId is provided from frontend:
	 *    - Check if it exists in SkillTestDetails table
	 *    - If exists, use it (don't generate new one)
	 *    - If not exists in SkillTestDetails, throw error
	 * 
	 * 2. If tempPayrollId is NOT provided from frontend:
	 *    - Check aadharNum + phoneNumber in SkillTestDetails, Employee, and EmpDetails tables
	 *    - If found, cannot generate (employee already exists)
	 *    - If not found, generate new tempPayrollId
	 * 
	 * 3. Generation logic:
	 *    - Get campus code from BasicInfoDTO.campusId
	 *    - Format: TEMP{campusCode}{4-digit-number}
	 *    - Check max tempPayrollId in BOTH SkillTestDetails and Employee tables
	 *    - Generate next number (increment from max)
	 * 
	 * @param hrEmployeeId HR Employee ID (emp_id) - the recruiter creating the new employee (used for created_by)
	 * @param basicInfo BasicInfoDTO containing new employee details, campusId, aadharNum, primaryMobileNo, and optional tempPayrollId
	 * @return ResponseEntity with tempPayrollId, employeeId, message, and the posted BasicInfoDTO
	 */
	@PostMapping("/generate-temp-payroll-id/{hrEmployeeId}")
	public ResponseEntity<TempPayrollIdResponseDTO> generateOrValidateTempPayrollId(
			@PathVariable Integer hrEmployeeId,
			@RequestBody BasicInfoDTO basicInfo) {
		
		TempPayrollIdResponseDTO response = employeeOnboardingService.generateOrValidateTempPayrollId(hrEmployeeId, basicInfo);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	/**
	 * POST endpoint to save all remaining tabs for an employee (after BasicInfo is saved)
	 * 
	 * This endpoint is used in the two-step onboarding process:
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
	 * @return ResponseEntity with save status, counts, and the posted RemainingTabsDTO
	 */
	@PostMapping("/save-remaining-tabs")
	public ResponseEntity<RemainingTabsResponseDTO> saveRemainingTabs(
			@RequestParam String tempPayrollId,
			@RequestBody RemainingTabsDTO remainingTabs) {
		
		RemainingTabsResponseDTO response = employeeOnboardingService.saveRemainingTabs(tempPayrollId, remainingTabs);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}
}

