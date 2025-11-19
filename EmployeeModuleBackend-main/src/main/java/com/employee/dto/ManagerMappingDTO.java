package com.employee.dto;

import java.sql.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Manager Mapping request.
 * Used to map employees based on City → Campus → Department → Designation hierarchy
 * and update their work starting date.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ManagerMappingDTO {
    
    /**
     * City ID - First level filter
     */
    private Integer cityId;
    
    /**
     * Campus ID - Second level filter (must belong to the selected city)
     */
    private Integer campusId;
    
    /**
     * Department ID - Third level filter (must have employees in the selected campus)
     */
    private Integer departmentId;
    
    /**
     * Designation ID (Position) - Fourth level filter (must belong to the selected department)
     */
    private Integer designationId;
    
    /**
     * Payroll ID of the employee to update (can be tempPayrollId or payRollId)
     */
    private String payrollId;
    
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
     * Work starting date to update for the selected employee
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

