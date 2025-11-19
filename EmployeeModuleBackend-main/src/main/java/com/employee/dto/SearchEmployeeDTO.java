package com.employee.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Employee Search request.
 * Used by EmployeeSearchService for dynamic employee search with hierarchical filtering.
 * All fields are optional - filters are combined with AND logic.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchEmployeeDTO {
    
    /**
     * State ID - Optional filter from Location section
     * Used by: EmployeeSearchService
     */
    private Integer stateId;
    
    /**
     * City ID - Optional filter from Location section
     * Used by: EmployeeSearchService
     */
    private Integer cityId;
    
    /**
     * Campus ID - Optional filter (filtered by City or State)
     * Used by: EmployeeSearchService
     */
    private Integer campusId;
    
    /**
     * Employee Type ID - Optional master dropdown filter
     * Used by: EmployeeSearchService
     */
    private Integer employeeTypeId;
    
    /**
     * Department ID - Optional master dropdown filter
     * Used by: EmployeeSearchService
     */
    private Integer departmentId;
    
    /**
     * Payroll ID - Optional text field filter
     * Searches in both temp_payroll_id and payroll_id columns
     * Used by: EmployeeSearchService
     */
    private String payrollId;
}

