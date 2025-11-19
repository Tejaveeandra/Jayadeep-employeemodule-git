package com.employee.dto;

import java.sql.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Bulk Manager Mapping request.
 * Used to map multiple employees (by payroll IDs) with the same campus, department, 
 * designation, reporting manager, and work starting date.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BulkManagerMappingDTO {
    
    /**
     * City ID - First level filter
     */
    private Integer cityId;
    
    /**
     * Campus ID - Second level filter (must belong to the selected city)
     */
    private Integer campusId;
    
    /**
     * Department ID - Third level filter
     */
    private Integer departmentId;
    
    /**
     * Designation ID (Position) - Fourth level filter
     */
    private Integer designationId;
    
    /**
     * List of Payroll IDs of employees to update (can be tempPayrollId or payRollId)
     */
    private List<String> payrollIds;
    
    /**
     * Manager ID (employeeId of the manager - this will be set as manager_id)
     * Optional: Can be null if not updating manager
     */
    private Integer managerId;
    
    /**
     * Reporting Manager ID (employeeId of the reporting manager - this will be set as reporting_manager_id)
     * Optional: Can be null if not updating reporting manager
     */
    private Integer reportingManagerId;
    
    /**
     * Work starting date to update for all selected employees
     */
    private Date workStartingDate;
    
    /**
     * Remark/Notes for this update (optional)
     */
    private String remark;
    
    /**
     * User ID who is performing this update (for audit fields)
     */
    private Integer updatedBy;
}

