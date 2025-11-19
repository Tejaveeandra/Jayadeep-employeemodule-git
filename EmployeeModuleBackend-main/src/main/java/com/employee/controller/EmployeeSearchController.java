package com.employee.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.employee.dto.EmployeeSearchResponseDTO;
import com.employee.dto.SearchEmployeeDTO;
import com.employee.service.EmployeeSearchService;

/**
 * Controller for Employee Search functionality.
 * Handles dynamic employee search with hierarchical filtering:
 * State → District → City → Campus → Employee
 * Along with master dropdowns (Employee Type, Department) and Payroll ID search.
 * 
 * This controller uses EmployeeSearchService for all business logic.
 */
@RestController
@RequestMapping("/api/employee/search")
public class EmployeeSearchController {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeSearchController.class);

    @Autowired
    private EmployeeSearchService employeeSearchService;

    /**
     * Search Employees with dynamic filters
     * Used by: EmployeeSearchService.searchEmployees()
     * 
     * GET /api/employee/search?stateId=41&cityId=11&campusId=921&employeeTypeId=1&departmentId=1&payrollId=HYD1111785
     * 
     * All filters are optional and combined with AND logic.
     * Employee must match ALL selected criteria to appear in results.
     * 
     * @param stateId Optional query parameter - filters by State
     * @param cityId Optional query parameter - filters by City
     * @param campusId Optional query parameter - filters by Campus
     * @param employeeTypeId Optional query parameter - filters by Employee Type
     * @param departmentId Optional query parameter - filters by Department
     * @param payrollId Optional query parameter - filters by Payroll ID
     * @return List of EmployeeSearchResponseDTO containing only name and payrollId
     */
    @GetMapping
    public ResponseEntity<List<EmployeeSearchResponseDTO>> searchEmployees(
            @RequestParam(required = false) Integer stateId,
            @RequestParam(required = false) Integer cityId,
            @RequestParam(required = false) Integer campusId,
            @RequestParam(required = false) Integer employeeTypeId,
            @RequestParam(required = false) Integer departmentId,
            @RequestParam(required = false) String payrollId) {
        logger.info("Received employee search request - stateId: {}, cityId: {}, campusId: {}, employeeTypeId: {}, departmentId: {}, payrollId: {}", 
                   stateId, cityId, campusId, employeeTypeId, departmentId, payrollId);
        
        // Create SearchEmployeeDTO from query parameters
        SearchEmployeeDTO searchDTO = new SearchEmployeeDTO();
        searchDTO.setStateId(stateId);
        searchDTO.setCityId(cityId);
        searchDTO.setCampusId(campusId);
        searchDTO.setEmployeeTypeId(employeeTypeId);
        searchDTO.setDepartmentId(departmentId);
        searchDTO.setPayrollId(payrollId);
        
        List<EmployeeSearchResponseDTO> employees = employeeSearchService.searchEmployees(searchDTO);
        
        logger.info("Found {} employees matching search criteria", employees.size());
        return new ResponseEntity<>(employees, HttpStatus.OK);
    }
}

