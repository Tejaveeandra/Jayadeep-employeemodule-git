package com.employee.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Employee Search response.
 * Contains only essential fields: name and payroll ID.
 * Used by EmployeeSearchService for search results.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeSearchResponseDTO {
    
    /**
     * Employee ID
     */
    private Integer empId;
    
    /**
     * Employee Full Name (first_name + last_name)
     */
    private String name;
    
    /**
     * Payroll ID (prefers payroll_id, falls back to temp_payroll_id)
     */
    private String payrollId;
}

