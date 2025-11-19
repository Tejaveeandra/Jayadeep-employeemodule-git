package com.employee.service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.employee.entity.Campus;
import com.employee.entity.Department;
import com.employee.entity.Designation;
import com.employee.entity.Employee;
import com.employee.exception.ResourceNotFoundException;
import com.employee.dto.ManagerMappingDTO;
import com.employee.dto.BulkManagerMappingDTO;
import com.employee.dto.UnmappingDTO;
import com.employee.dto.BulkUnmappingDTO;
import com.employee.repository.CampusRepository;
import com.employee.repository.CityRepository;
import com.employee.repository.DepartmentRepository;
import com.employee.repository.DesignationRepository;
import com.employee.repository.EmployeeRepository;

/**
 * Service for Manager Mapping functionality.
 * Handles the hierarchy: City → Campus → Department → Designation → Employees
 * and updates work starting date for selected employees.
 */
@Service
public class ManagerMappingService {
    
    @Autowired
    private CityRepository cityRepository;
    
    @Autowired
    private CampusRepository campusRepository;
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
    @Autowired
    private DesignationRepository designationRepository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    /**
     * Maps employee based on payrollId and updates their details.
     * 
     * Flow:
     * 1. Validate City
     * 2. Validate Campus (must belong to City)
     * 3. Validate Department exists and is active (master table - independent)
     * 4. Validate Designation exists and is active
     * 5. Find Employee by payrollId
     * 6. Validate Employee is active
     * 7. Validate Manager (managerId) exists and is active (if provided)
     * 8. Validate Reporting Manager (reportingManagerId) exists and is active (if provided)
     * 9. Update employee: campus, department, designation, manager, reporting manager, work starting date, remarks
     * 
     * @param mappingDTO The manager mapping request DTO
     * @return The same ManagerMappingDTO that was passed in
     */
    @Transactional
    public ManagerMappingDTO mapEmployeesAndUpdateWorkDate(ManagerMappingDTO mappingDTO) {
        // Validate required fields
        validateMappingDTO(mappingDTO);
        
        // Step 1: Validate City exists
        cityRepository.findById(mappingDTO.getCityId())
            .orElseThrow(() -> new ResourceNotFoundException("City not found with ID: " + mappingDTO.getCityId()));
        
        // Step 2: Validate Campus is active and exists in the City
        Campus campus = campusRepository.findByCampusIdAndIsActive(mappingDTO.getCampusId(), 1)
            .orElseThrow(() -> new ResourceNotFoundException("Active Campus not found with ID: " + mappingDTO.getCampusId()));
        
        if (campus.getCity() == null || campus.getCity().getCityId() != mappingDTO.getCityId()) {
            throw new ResourceNotFoundException(
                String.format("Campus with ID %d is not assigned to City with ID %d", 
                            mappingDTO.getCampusId(), mappingDTO.getCityId()));
        }
        
        // Step 3: Validate Department exists and is active (master table - no dependency on campus)
        Department department = departmentRepository.findByIdAndIsActive(mappingDTO.getDepartmentId(), 1)
            .orElseThrow(() -> new ResourceNotFoundException("Active Department not found with ID: " + mappingDTO.getDepartmentId()));
        
        // Step 4: Validate Designation exists, is active, and belongs to the Department
        Designation designation = designationRepository.findByIdAndIsActive(mappingDTO.getDesignationId(), 1)
            .orElseThrow(() -> new ResourceNotFoundException("Active Designation not found with ID: " + mappingDTO.getDesignationId()));
        
        if (designation.getDepartment() == null || designation.getDepartment().getDepartment_id() != mappingDTO.getDepartmentId()) {
            throw new ResourceNotFoundException(
                String.format("Designation with ID %d does not belong to Department with ID %d", 
                            mappingDTO.getDesignationId(), mappingDTO.getDepartmentId()));
        }
        
        // Step 5: Find Employee by payrollId
        Employee employee = findEmployeeByPayrollId(mappingDTO.getPayrollId());
        
        // Step 6: Validate Employee is active
        if (employee.getIs_active() != 1) {
            throw new ResourceNotFoundException("Employee with payrollId " + mappingDTO.getPayrollId() + " is not active");
        }
        
        // Step 7: Assign Manager - only if provided
        // Treat 0 as null
        Employee manager = null;
        Integer managerIdValue = mappingDTO.getManagerId();
        if (managerIdValue != null && managerIdValue != 0) {
            // Manager ID provided - validate it
            final Integer managerId = managerIdValue; // Make it final for lambda
            manager = employeeRepository.findById(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager not found with ID: " + managerId));
            
            if (manager.getIs_active() != 1) {
                throw new ResourceNotFoundException("Manager with ID " + managerId + " is not active");
            }
        }
        // If managerId is not provided (null or 0), manager remains null - no auto-assignment
        
        // Step 8: Assign Reporting Manager - only if provided
        // Treat 0 as null
        Employee reportingManager = null;
        Integer reportingManagerIdValue = mappingDTO.getReportingManagerId();
        if (reportingManagerIdValue != null && reportingManagerIdValue != 0) {
            // Reporting Manager ID provided - validate it
            final Integer reportingManagerId = reportingManagerIdValue; // Make it final for lambda
            reportingManager = employeeRepository.findById(reportingManagerId)
                .orElseThrow(() -> new ResourceNotFoundException("Reporting Manager not found with ID: " + reportingManagerId));
            
            if (reportingManager.getIs_active() != 1) {
                throw new ResourceNotFoundException("Reporting Manager with ID " + reportingManagerId + " is not active");
            }
        }
        // If reportingManagerId is not provided (null or 0), reportingManager remains null - no auto-assignment
        
        // Step 9: Update employee with all fields
        employee.setCampus_id(campus);
        employee.setDepartment(department);
        employee.setDesignation(designation);
        
        // Update manager_id if provided
        if (manager != null) {
            employee.setEmployee_manager_id(manager);
        }
        
        // Update reporting_manager_id if provided
        if (reportingManager != null) {
            employee.setEmployee_reporting_id(reportingManager);
        }
        employee.setDate_of_join(mappingDTO.getWorkStartingDate());
        employee.setUpdated_by(mappingDTO.getUpdatedBy() != null ? mappingDTO.getUpdatedBy() : 1);
        employee.setUpdated_date(new Timestamp(System.currentTimeMillis()));
        
        // Update remarks: if value exists and is not empty, set it; otherwise set to null
        if (mappingDTO.getRemark() != null && !mappingDTO.getRemark().trim().isEmpty()) {
            employee.setRemarks(mappingDTO.getRemark().trim());
        } else {
            employee.setRemarks(null);
        }
        
        employeeRepository.save(employee);
        
        return mappingDTO; // Return the request DTO
    }
    
    /**
     * Maps multiple employees based on payrollIds and updates their details with the same values.
     * 
     * Flow:
     * 1. Validate City
     * 2. Validate Campus (must belong to City)
     * 3. Validate Department exists and is active (master table - independent)
     * 4. Validate Designation exists and is active
     * 5. Validate Manager (managerId) exists and is active (if provided)
     * 6. Validate Reporting Manager (reportingManagerId) exists and is active (if provided)
     * 7. For each payrollId:
     *    - Find Employee by payrollId
     *    - Validate Employee is active
     *    - Update employee: campus, department, designation, manager, reporting manager, work starting date, remarks
     * 
     * @param bulkMappingDTO The bulk manager mapping request DTO
     * @return The same BulkManagerMappingDTO that was passed in
     */
    @Transactional
    public BulkManagerMappingDTO mapMultipleEmployeesAndUpdateWorkDate(BulkManagerMappingDTO bulkMappingDTO) {
        // Validate required fields
        validateBulkMappingDTO(bulkMappingDTO);
        
        // Step 1: Validate City exists
        cityRepository.findById(bulkMappingDTO.getCityId())
            .orElseThrow(() -> new ResourceNotFoundException("City not found with ID: " + bulkMappingDTO.getCityId()));
        
        // Step 2: Validate Campus is active and exists in the City
        Campus campus = campusRepository.findByCampusIdAndIsActive(bulkMappingDTO.getCampusId(), 1)
            .orElseThrow(() -> new ResourceNotFoundException("Active Campus not found with ID: " + bulkMappingDTO.getCampusId()));
        
        if (campus.getCity() == null || campus.getCity().getCityId() != bulkMappingDTO.getCityId()) {
            throw new ResourceNotFoundException(
                String.format("Campus with ID %d is not assigned to City with ID %d", 
                            bulkMappingDTO.getCampusId(), bulkMappingDTO.getCityId()));
        }
        
        // Step 3: Validate Department exists and is active (master table - no dependency on campus)
        Department department = departmentRepository.findByIdAndIsActive(bulkMappingDTO.getDepartmentId(), 1)
            .orElseThrow(() -> new ResourceNotFoundException("Active Department not found with ID: " + bulkMappingDTO.getDepartmentId()));
        
        // Step 4: Validate Designation exists, is active, and belongs to the Department
        Designation designation = designationRepository.findByIdAndIsActive(bulkMappingDTO.getDesignationId(), 1)
            .orElseThrow(() -> new ResourceNotFoundException("Active Designation not found with ID: " + bulkMappingDTO.getDesignationId()));
        
        if (designation.getDepartment() == null || designation.getDepartment().getDepartment_id() != bulkMappingDTO.getDepartmentId()) {
            throw new ResourceNotFoundException(
                String.format("Designation with ID %d does not belong to Department with ID %d", 
                            bulkMappingDTO.getDesignationId(), bulkMappingDTO.getDepartmentId()));
        }
        
        // Step 5: Assign Manager - only if provided
        // Treat 0 as null
        Employee manager = null;
        Integer managerIdValue = bulkMappingDTO.getManagerId();
        if (managerIdValue != null && managerIdValue != 0) {
            // Manager ID provided - validate it
            final Integer managerId = managerIdValue; // Make it final for lambda
            manager = employeeRepository.findById(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager not found with ID: " + managerId));
            
            if (manager.getIs_active() != 1) {
                throw new ResourceNotFoundException("Manager with ID " + managerId + " is not active");
            }
        }
        // If managerId is not provided (null or 0), manager remains null - no auto-assignment
        
        // Step 6: Assign Reporting Manager - only if provided
        // Treat 0 as null
        Employee reportingManager = null;
        Integer reportingManagerIdValue = bulkMappingDTO.getReportingManagerId();
        if (reportingManagerIdValue != null && reportingManagerIdValue != 0) {
            // Reporting Manager ID provided - validate it
            final Integer reportingManagerId = reportingManagerIdValue; // Make it final for lambda
            reportingManager = employeeRepository.findById(reportingManagerId)
                .orElseThrow(() -> new ResourceNotFoundException("Reporting Manager not found with ID: " + reportingManagerId));
            
            if (reportingManager.getIs_active() != 1) {
                throw new ResourceNotFoundException("Reporting Manager with ID " + reportingManagerId + " is not active");
            }
        }
        // If reportingManagerId is not provided (null or 0), reportingManager remains null - no auto-assignment
        
        // Step 7: Process each payrollId
        List<String> processedPayrollIds = new ArrayList<>();
        List<String> failedPayrollIds = new ArrayList<>();
        
        for (String payrollId : bulkMappingDTO.getPayrollIds()) {
            try {
                // Find Employee by payrollId
                Employee employee = findEmployeeByPayrollId(payrollId);
                
                // Validate Employee is active
                if (employee.getIs_active() != 1) {
                    failedPayrollIds.add(payrollId + " (not active)");
                    continue;
                }
                
                // For bulk operations, make sure manager/reporting manager is not the current employee
                Employee employeeManager = manager;
                Employee employeeReportingManager = reportingManager;
                
                if (employeeManager != null && employeeManager.getEmp_id() == employee.getEmp_id()) {
                    employeeManager = null;
                }
                
                if (employeeReportingManager != null && employeeReportingManager.getEmp_id() == employee.getEmp_id()) {
                    employeeReportingManager = null;
                }
                
                // Update employee with all fields
                employee.setCampus_id(campus);
                employee.setDepartment(department);
                employee.setDesignation(designation);
                
                // Update manager_id if provided
                if (employeeManager != null) {
                    employee.setEmployee_manager_id(employeeManager);
                }
                
                // Update reporting_manager_id if provided
                if (employeeReportingManager != null) {
                    employee.setEmployee_reporting_id(employeeReportingManager);
                }
                employee.setDate_of_join(bulkMappingDTO.getWorkStartingDate());
                employee.setUpdated_by(bulkMappingDTO.getUpdatedBy() != null ? bulkMappingDTO.getUpdatedBy() : 1);
                employee.setUpdated_date(new Timestamp(System.currentTimeMillis()));
                
                // Update remarks: if value exists and is not empty, set it; otherwise set to null
                if (bulkMappingDTO.getRemark() != null && !bulkMappingDTO.getRemark().trim().isEmpty()) {
                    employee.setRemarks(bulkMappingDTO.getRemark().trim());
                } else {
                    employee.setRemarks(null);
                }
                
                employeeRepository.save(employee);
                processedPayrollIds.add(payrollId);
                
            } catch (ResourceNotFoundException e) {
                failedPayrollIds.add(payrollId + " (not found)");
            } catch (Exception e) {
                failedPayrollIds.add(payrollId + " (" + e.getMessage() + ")");
            }
        }
        
        return bulkMappingDTO; // Return the request DTO
    }
    
    /**
     * Finds employee by payrollId (checks both tempPayrollId and payRollId).
     * 
     * @param payrollId Payroll ID (can be tempPayrollId or payRollId)
     * @return Employee found by payrollId
     * @throws ResourceNotFoundException if employee not found
     */
    private Employee findEmployeeByPayrollId(String payrollId) {
        if (payrollId == null || payrollId.trim().isEmpty()) {
            throw new IllegalArgumentException("payrollId is required");
        }
        
        // Try to find by tempPayrollId first
        Optional<Employee> employeeByTemp = employeeRepository.findByTempPayrollId(payrollId);
        if (employeeByTemp.isPresent()) {
            return employeeByTemp.get();
        }
        
        // Try to find by payRollId
        Optional<Employee> employeeByPayroll = employeeRepository.findByPayRollId(payrollId);
        if (employeeByPayroll.isPresent()) {
            return employeeByPayroll.get();
        }
        
        throw new ResourceNotFoundException("Employee not found with payrollId: " + payrollId);
    }
    
    /**
     * Validates the ManagerMappingDTO for required fields.
     * 
     * @param mappingDTO The DTO to validate
     * @throws IllegalArgumentException if any required field is null or invalid
     */
    private void validateMappingDTO(ManagerMappingDTO mappingDTO) {
        if (mappingDTO == null) {
            throw new IllegalArgumentException("ManagerMappingDTO cannot be null");
        }
        if (mappingDTO.getCityId() == null) {
            throw new IllegalArgumentException("cityId is required");
        }
        if (mappingDTO.getCampusId() == null) {
            throw new IllegalArgumentException("campusId is required");
        }
        if (mappingDTO.getDepartmentId() == null) {
            throw new IllegalArgumentException("departmentId is required");
        }
        if (mappingDTO.getDesignationId() == null) {
            throw new IllegalArgumentException("designationId is required");
        }
        if (mappingDTO.getPayrollId() == null || mappingDTO.getPayrollId().trim().isEmpty()) {
            throw new IllegalArgumentException("payrollId is required");
        }
        if (mappingDTO.getWorkStartingDate() == null) {
            throw new IllegalArgumentException("workStartingDate is required");
        }
    }
    
    /**
     * Validates the BulkManagerMappingDTO for required fields.
     * 
     * @param bulkMappingDTO The DTO to validate
     * @throws IllegalArgumentException if any required field is null or invalid
     */
    private void validateBulkMappingDTO(BulkManagerMappingDTO bulkMappingDTO) {
        if (bulkMappingDTO == null) {
            throw new IllegalArgumentException("BulkManagerMappingDTO cannot be null");
        }
        if (bulkMappingDTO.getCityId() == null) {
            throw new IllegalArgumentException("cityId is required");
        }
        if (bulkMappingDTO.getCampusId() == null) {
            throw new IllegalArgumentException("campusId is required");
        }
        if (bulkMappingDTO.getDepartmentId() == null) {
            throw new IllegalArgumentException("departmentId is required");
        }
        if (bulkMappingDTO.getDesignationId() == null) {
            throw new IllegalArgumentException("designationId is required");
        }
        if (bulkMappingDTO.getPayrollIds() == null || bulkMappingDTO.getPayrollIds().isEmpty()) {
            throw new IllegalArgumentException("payrollIds list is required and cannot be empty");
        }
        // Validate that all payrollIds in the list are not null or empty
        for (String payrollId : bulkMappingDTO.getPayrollIds()) {
            if (payrollId == null || payrollId.trim().isEmpty()) {
                throw new IllegalArgumentException("payrollIds list cannot contain null or empty values");
            }
        }
        if (bulkMappingDTO.getWorkStartingDate() == null) {
            throw new IllegalArgumentException("workStartingDate is required");
        }
    }
    
    /**
     * Unmaps manager and/or reporting manager from a single employee.
     * Does not require department or designation - but requires city, campus, and last date of working.
     * 
     * Flow:
     * 1. Validate City exists
     * 2. Validate Campus (must belong to City)
     * 3. Find Employee by payrollId
     * 4. Validate Employee is active
     * 5. Update campus
     * 6. Set manager_id to null if provided managerId matches current manager
     * 7. Set reporting_manager_id to null if provided reportingManagerId matches current reporting manager
     * 8. Update last date of working (contract end date)
     * 9. Update remarks (set to null if empty)
     * 10. Update employee
     * 
     * @param unmappingDTO The unmapping request DTO
     * @return The same UnmappingDTO that was passed in
     */
    @Transactional
    public UnmappingDTO unmapEmployee(UnmappingDTO unmappingDTO) {
        // Validate required fields
        if (unmappingDTO == null) {
            throw new IllegalArgumentException("UnmappingDTO cannot be null");
        }
        if (unmappingDTO.getCityId() == null) {
            throw new IllegalArgumentException("cityId is required");
        }
        if (unmappingDTO.getCampusId() == null) {
            throw new IllegalArgumentException("campusId is required");
        }
        if (unmappingDTO.getPayrollId() == null || unmappingDTO.getPayrollId().trim().isEmpty()) {
            throw new IllegalArgumentException("payrollId is required");
        }
        if (unmappingDTO.getLastDate() == null) {
            throw new IllegalArgumentException("lastDate is required");
        }
        
        // Step 1: Validate City exists
        cityRepository.findById(unmappingDTO.getCityId())
            .orElseThrow(() -> new ResourceNotFoundException("City not found with ID: " + unmappingDTO.getCityId()));
        
        // Step 2: Validate Campus is active and exists in the City
        Campus campus = campusRepository.findByCampusIdAndIsActive(unmappingDTO.getCampusId(), 1)
            .orElseThrow(() -> new ResourceNotFoundException("Active Campus not found with ID: " + unmappingDTO.getCampusId()));
        
        if (campus.getCity() == null || campus.getCity().getCityId() != unmappingDTO.getCityId()) {
            throw new ResourceNotFoundException(
                String.format("Campus with ID %d is not assigned to City with ID %d", 
                            unmappingDTO.getCampusId(), unmappingDTO.getCityId()));
        }
        
        // Step 3: Find Employee by payrollId
        Employee employee = findEmployeeByPayrollId(unmappingDTO.getPayrollId());
        
        // Step 4: Validate Employee is active
        if (employee.getIs_active() != 1) {
            throw new ResourceNotFoundException("Employee with payrollId " + unmappingDTO.getPayrollId() + " is not active");
        }
        
        // Step 5: Update campus
        employee.setCampus_id(campus);
        
        // Step 6: Unmap manager if the provided managerId matches the current manager
        // Treat 0 or null as "don't touch this field"
        Integer managerIdValue = unmappingDTO.getManagerId();
        if (managerIdValue != null && managerIdValue != 0) {
            if (employee.getEmployee_manager_id() != null && 
                employee.getEmployee_manager_id().getEmp_id() == managerIdValue) {
                employee.setEmployee_manager_id(null);
            } else if (employee.getEmployee_manager_id() == null) {
                throw new ResourceNotFoundException(
                    "Employee does not have a manager assigned to unmap");
            } else {
                throw new ResourceNotFoundException(
                    String.format("Employee's current manager ID (%d) does not match the provided managerId (%d)", 
                                employee.getEmployee_manager_id().getEmp_id(), managerIdValue));
            }
        }
        // If managerId is null or 0, don't touch the manager field
        
        // Step 7: Unmap reporting manager if the provided reportingManagerId matches the current reporting manager
        // Treat 0 or null as "don't touch this field"
        Integer reportingManagerIdValue = unmappingDTO.getReportingManagerId();
        if (reportingManagerIdValue != null && reportingManagerIdValue != 0) {
            if (employee.getEmployee_reporting_id() != null && 
                employee.getEmployee_reporting_id().getEmp_id() == reportingManagerIdValue) {
                employee.setEmployee_reporting_id(null);
            } else if (employee.getEmployee_reporting_id() == null) {
                throw new ResourceNotFoundException(
                    "Employee does not have a reporting manager assigned to unmap");
            } else {
                throw new ResourceNotFoundException(
                    String.format("Employee's current reporting manager ID (%d) does not match the provided reportingManagerId (%d)", 
                                employee.getEmployee_reporting_id().getEmp_id(), reportingManagerIdValue));
            }
        }
        // If reportingManagerId is null or 0, don't touch the reporting manager field
        
        // Step 8: Update last date of working (contract end date)
        employee.setContract_end_date(unmappingDTO.getLastDate());
        
        // Step 9: Update remarks: if value exists and is not empty, set it; otherwise set to null
        if (unmappingDTO.getRemark() != null && !unmappingDTO.getRemark().trim().isEmpty()) {
            employee.setRemarks(unmappingDTO.getRemark().trim());
        } else {
            employee.setRemarks(null);
        }
        
        // Step 10: Update audit fields
        employee.setUpdated_by(unmappingDTO.getUpdatedBy() != null ? unmappingDTO.getUpdatedBy() : 1);
        employee.setUpdated_date(new Timestamp(System.currentTimeMillis()));
        
        employeeRepository.save(employee);
        
        return unmappingDTO;
    }
    
    /**
     * Unmaps manager and/or reporting manager from multiple employees in bulk.
     * Does not require department or designation - but requires city, campus, and last date of working.
     * 
     * Flow:
     * 1. Validate City exists
     * 2. Validate Campus (must belong to City)
     * 3. For each payrollId in the list:
     *    - Find Employee by payrollId
     *    - Validate Employee is active
     *    - Update campus
     *    - Set manager_id to null if provided managerId matches current manager
     *    - Set reporting_manager_id to null if provided reportingManagerId matches current reporting manager
     *    - Update last date of working (contract end date)
     *    - Update remarks (set to null if empty)
     *    - Update employee
     * 
     * @param bulkUnmappingDTO The bulk unmapping request DTO
     * @return The same BulkUnmappingDTO that was passed in
     */
    @Transactional
    public BulkUnmappingDTO unmapMultipleEmployees(BulkUnmappingDTO bulkUnmappingDTO) {
        // Validate required fields
        if (bulkUnmappingDTO == null) {
            throw new IllegalArgumentException("BulkUnmappingDTO cannot be null");
        }
        if (bulkUnmappingDTO.getCityId() == null) {
            throw new IllegalArgumentException("cityId is required");
        }
        if (bulkUnmappingDTO.getCampusId() == null) {
            throw new IllegalArgumentException("campusId is required");
        }
        if (bulkUnmappingDTO.getPayrollIds() == null || bulkUnmappingDTO.getPayrollIds().isEmpty()) {
            throw new IllegalArgumentException("payrollIds list is required and cannot be empty");
        }
        // Validate that all payrollIds in the list are not null or empty
        for (String payrollId : bulkUnmappingDTO.getPayrollIds()) {
            if (payrollId == null || payrollId.trim().isEmpty()) {
                throw new IllegalArgumentException("payrollIds list cannot contain null or empty values");
            }
        }
        if (bulkUnmappingDTO.getLastDate() == null) {
            throw new IllegalArgumentException("lastDate is required");
        }
        
        // Step 1: Validate City exists
        cityRepository.findById(bulkUnmappingDTO.getCityId())
            .orElseThrow(() -> new ResourceNotFoundException("City not found with ID: " + bulkUnmappingDTO.getCityId()));
        
        // Step 2: Validate Campus is active and exists in the City
        Campus campus = campusRepository.findByCampusIdAndIsActive(bulkUnmappingDTO.getCampusId(), 1)
            .orElseThrow(() -> new ResourceNotFoundException("Active Campus not found with ID: " + bulkUnmappingDTO.getCampusId()));
        
        if (campus.getCity() == null || campus.getCity().getCityId() != bulkUnmappingDTO.getCityId()) {
            throw new ResourceNotFoundException(
                String.format("Campus with ID %d is not assigned to City with ID %d", 
                            bulkUnmappingDTO.getCampusId(), bulkUnmappingDTO.getCityId()));
        }
        
        // Step 3: Process each payrollId
        List<String> processedPayrollIds = new ArrayList<>();
        List<String> failedPayrollIds = new ArrayList<>();
        
        for (String payrollId : bulkUnmappingDTO.getPayrollIds()) {
            try {
                // Find Employee by payrollId
                Employee employee = findEmployeeByPayrollId(payrollId);
                
                // Validate Employee is active
                if (employee.getIs_active() != 1) {
                    failedPayrollIds.add(payrollId + " (not active)");
                    continue;
                }
                
                // Update campus
                employee.setCampus_id(campus);
                
                // Unmap manager if the provided managerId matches the current manager
                // Treat 0 or null as "don't touch this field"
                Integer managerIdValue = bulkUnmappingDTO.getManagerId();
                if (managerIdValue != null && managerIdValue != 0) {
                    if (employee.getEmployee_manager_id() != null && 
                        employee.getEmployee_manager_id().getEmp_id() == managerIdValue) {
                        employee.setEmployee_manager_id(null);
                    } else if (employee.getEmployee_manager_id() == null) {
                        failedPayrollIds.add(payrollId + " (no manager assigned)");
                        continue;
                    } else {
                        failedPayrollIds.add(payrollId + " (manager ID mismatch: current=" + 
                                            employee.getEmployee_manager_id().getEmp_id() + 
                                            ", provided=" + managerIdValue + ")");
                        continue;
                    }
                }
                // If managerId is null or 0, don't touch the manager field
                
                // Unmap reporting manager if the provided reportingManagerId matches the current reporting manager
                // Treat 0 or null as "don't touch this field"
                Integer reportingManagerIdValue = bulkUnmappingDTO.getReportingManagerId();
                if (reportingManagerIdValue != null && reportingManagerIdValue != 0) {
                    if (employee.getEmployee_reporting_id() != null && 
                        employee.getEmployee_reporting_id().getEmp_id() == reportingManagerIdValue) {
                        employee.setEmployee_reporting_id(null);
                    } else if (employee.getEmployee_reporting_id() == null) {
                        failedPayrollIds.add(payrollId + " (no reporting manager assigned)");
                        continue;
                    } else {
                        failedPayrollIds.add(payrollId + " (reporting manager ID mismatch: current=" + 
                                            employee.getEmployee_reporting_id().getEmp_id() + 
                                            ", provided=" + reportingManagerIdValue + ")");
                        continue;
                    }
                }
                // If reportingManagerId is null or 0, don't touch the reporting manager field
                
                // Update last date of working (contract end date)
                employee.setContract_end_date(bulkUnmappingDTO.getLastDate());
                
                // Update remarks: if value exists and is not empty, set it; otherwise set to null
                if (bulkUnmappingDTO.getRemark() != null && !bulkUnmappingDTO.getRemark().trim().isEmpty()) {
                    employee.setRemarks(bulkUnmappingDTO.getRemark().trim());
                } else {
                    employee.setRemarks(null);
                }
                
                // Update audit fields
                employee.setUpdated_by(bulkUnmappingDTO.getUpdatedBy() != null ? bulkUnmappingDTO.getUpdatedBy() : 1);
                employee.setUpdated_date(new Timestamp(System.currentTimeMillis()));
                
                employeeRepository.save(employee);
                processedPayrollIds.add(payrollId);
                
            } catch (ResourceNotFoundException e) {
                failedPayrollIds.add(payrollId + " (not found)");
            } catch (Exception e) {
                failedPayrollIds.add(payrollId + " (" + e.getMessage() + ")");
            }
        }
        
        return bulkUnmappingDTO;
    }
}

