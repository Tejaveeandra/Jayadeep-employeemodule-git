package com.employee.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.employee.dto.EmployeeSearchResponseDTO;
import com.employee.dto.SearchEmployeeDTO;
import com.employee.entity.Campus;
import com.employee.entity.City;
import com.employee.entity.Department;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeType;
import com.employee.exception.ResourceNotFoundException;
import com.employee.repository.CampusRepository;
import com.employee.repository.CityRepository;
import com.employee.repository.DepartmentRepository;
import com.employee.repository.EmployeeRepository;
import com.employee.repository.EmployeeTypeRepository;

/**
 * Service for Employee Search functionality.
 * Handles dynamic employee search with hierarchical filtering:
 * State → District → City → Campus → Employee
 * Along with master dropdowns (Employee Type, Department) and Payroll ID search.
 * 
 * This service is separate from other employee services for better organization.
 */
@Service
@Transactional
public class EmployeeSearchService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeSearchService.class);

    @Autowired
    private CityRepository cityRepository;

    @Autowired
    private CampusRepository campusRepository;

    @Autowired
    private EmployeeTypeRepository employeeTypeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    /**
     * Search Employees with dynamic filters
     * Used by: EmployeeSearchController
     * 
     * IMPORTANT: If ONLY payrollId is provided (all other filters are null), 
     * returns empty list. At least one additional filter (state, city, campus, 
     * department, or employee type) must be provided along with payrollId.
     * 
     * @param searchDTO Search criteria (all fields optional, combined with AND logic)
     * @return List of EmployeeSearchResponseDTO containing only name and payrollId
     */
    public List<EmployeeSearchResponseDTO> searchEmployees(SearchEmployeeDTO searchDTO) {
        logger.info("EmployeeSearchService: Searching employees with filters: {}", searchDTO);
        
        // Step 1: Validate that if payrollId is provided, at least one other filter must also be provided
        if (searchDTO.getPayrollId() != null && !searchDTO.getPayrollId().trim().isEmpty()) {
            boolean hasOtherFilter = searchDTO.getStateId() != null ||
                                    searchDTO.getCityId() != null ||
                                    searchDTO.getCampusId() != null ||
                                    searchDTO.getEmployeeTypeId() != null ||
                                    searchDTO.getDepartmentId() != null;
            
            if (!hasOtherFilter) {
                logger.warn("⚠️ Search rejected: Only payrollId provided without any other filter. At least one additional filter (state, city, campus, department, or employee type) is required.");
                throw new ResourceNotFoundException("Cannot search with only payrollId. Please provide at least one additional filter (state, city, campus, department, or employee type) along with payrollId.");
            }
        }
        
        // Step 2: Validate all hierarchical relationships
        validateSearchFilters(searchDTO);
        
        // Step 3: Execute dynamic query
        // All filters are optional and combined with AND logic
        List<Employee> employees = employeeRepository.searchEmployees(
            searchDTO.getStateId(),
            searchDTO.getCityId(),
            searchDTO.getCampusId(),
            searchDTO.getEmployeeTypeId(),
            searchDTO.getDepartmentId(),
            searchDTO.getPayrollId()
        );
        
        // Step 4: If payrollId is provided with other filters and no results found, throw exception
        if (searchDTO.getPayrollId() != null && !searchDTO.getPayrollId().trim().isEmpty() && employees.isEmpty()) {
            String errorMessage = buildNoMatchErrorMessage(searchDTO);
            logger.warn("⚠️ No employee found with payrollId '{}' matching the selected filters: {}", 
                       searchDTO.getPayrollId(), errorMessage);
            throw new ResourceNotFoundException(errorMessage);
        }
        
        // Step 5: Map to response DTO (only name and payrollId)
        List<EmployeeSearchResponseDTO> responseList = employees.stream()
                .map(emp -> {
                    // Build full name
                    String firstName = emp.getFirst_name() != null ? emp.getFirst_name() : "";
                    String lastName = emp.getLast_name() != null ? emp.getLast_name() : "";
                    String fullName = (firstName + " " + lastName).trim();
                    
                    // Get payroll ID (prefer payroll_id, fallback to temp_payroll_id)
                    String payrollId = emp.getPayRollId() != null && !emp.getPayRollId().isEmpty() 
                            ? emp.getPayRollId() 
                            : (emp.getTempPayrollId() != null ? emp.getTempPayrollId() : "");
                    
                    return new EmployeeSearchResponseDTO(
                        emp.getEmp_id(),
                        fullName,
                        payrollId
                    );
                })
                .collect(Collectors.toList());
        
        logger.info("Found {} employees matching search criteria", responseList.size());
        return responseList;
    }

    /**
     * Builds error message when payrollId doesn't match the selected filters
     * Used by: EmployeeSearchService.searchEmployees()
     */
    private String buildNoMatchErrorMessage(SearchEmployeeDTO searchDTO) {
        StringBuilder message = new StringBuilder("Employee with payrollId '");
        message.append(searchDTO.getPayrollId());
        message.append("' not found");
        
        List<String> filters = new ArrayList<>();
        
        if (searchDTO.getStateId() != null) {
            filters.add("State");
        }
        if (searchDTO.getCityId() != null) {
            filters.add("City");
        }
        if (searchDTO.getCampusId() != null) {
            filters.add("Campus");
        }
        if (searchDTO.getDepartmentId() != null) {
            filters.add("Department");
        }
        if (searchDTO.getEmployeeTypeId() != null) {
            filters.add("Employee Type");
        }
        
        if (!filters.isEmpty()) {
            message.append(" matching the selected ");
            if (filters.size() == 1) {
                message.append(filters.get(0));
            } else {
                message.append(String.join(", ", filters.subList(0, filters.size() - 1)));
                message.append(" and ").append(filters.get(filters.size() - 1));
            }
        }
        
        message.append(".");
        return message.toString();
    }
    
    /**
     * Helper method to validate search filters
     * Used by: EmployeeSearchService.searchEmployees()
     */
    private void validateSearchFilters(SearchEmployeeDTO searchDTO) {
        // Validate State → City
        if (searchDTO.getStateId() != null && searchDTO.getCityId() != null) {
            City city = cityRepository.findById(searchDTO.getCityId())
                    .orElseThrow(() -> new ResourceNotFoundException("City not found with ID: " + searchDTO.getCityId()));
            
            if (city.getDistrict().getState().getStateId() != searchDTO.getStateId()) {
                throw new IllegalArgumentException("City does not belong to selected State");
            }
        }
        
        // Validate City → Campus
        if (searchDTO.getCityId() != null && searchDTO.getCampusId() != null) {
            Campus campus = campusRepository.findById(searchDTO.getCampusId())
                    .orElseThrow(() -> new ResourceNotFoundException("Campus not found with ID: " + searchDTO.getCampusId()));
            
            if (campus.getCity().getCityId() != searchDTO.getCityId()) {
                throw new IllegalArgumentException("Campus does not belong to selected City");
            }
        }
        
        // Validate State → Campus (when no City selected)
        if (searchDTO.getStateId() != null && searchDTO.getCampusId() != null && searchDTO.getCityId() == null) {
            Campus campus = campusRepository.findById(searchDTO.getCampusId())
                    .orElseThrow(() -> new ResourceNotFoundException("Campus not found with ID: " + searchDTO.getCampusId()));
            
            if (campus.getCity().getDistrict().getState().getStateId() != searchDTO.getStateId()) {
                throw new IllegalArgumentException("Campus does not belong to selected State");
            }
        }
        
        // Validate Employee Type
        if (searchDTO.getEmployeeTypeId() != null) {
            EmployeeType empType = employeeTypeRepository.findById(searchDTO.getEmployeeTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Employee Type not found with ID: " + searchDTO.getEmployeeTypeId()));
            
            if (empType.getIsActive() != 1) {
                throw new IllegalArgumentException("Employee Type is not active");
            }
        }
        
        // Validate Department
        if (searchDTO.getDepartmentId() != null) {
            Department dept = departmentRepository.findById(searchDTO.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + searchDTO.getDepartmentId()));
            
            if (dept.getIsActive() != 1) {
                throw new IllegalArgumentException("Department is not active");
            }
        }
    }
}

