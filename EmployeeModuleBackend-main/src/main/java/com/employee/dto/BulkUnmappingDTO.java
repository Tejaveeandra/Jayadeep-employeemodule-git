package com.employee.dto;

import java.sql.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Bulk Unmapping request.
 * Used to unmap (remove) manager and/or reporting manager from multiple employees.
 * Does not require department or designation - but includes city, campus, and last date of working.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BulkUnmappingDTO {
    
    /**
     * City ID - First level filter
     */
    private Integer cityId;
    
    /**
     * Campus ID - Second level filter (must belong to the selected city)
     */
    private Integer campusId;
    
    /**
     * List of Payroll IDs of employees to unmap (can be tempPayrollId or payRollId)
     */
    private List<String> payrollIds;
    
    /**
     * Manager Employee ID to unmap (remove mapping)
     * If provided (not null and not 0), the manager_id will be set to null only if it matches this ID for each employee
     * If null or 0, the manager field will not be touched for any employee
     */
    private Integer managerId;
    
    /**
     * Reporting Manager Employee ID to unmap (remove mapping)
     * If provided (not null and not 0), the reporting_manager_id will be set to null only if it matches this ID for each employee
     * If null or 0, the reporting manager field will not be touched for any employee
     */
    private Integer reportingManagerId;
    
    /**
     * Last date of working (contract end date) to update for all selected employees
     */
    private Date lastDate;
    
    /**
     * Remark/Notes for this unmapping (optional)
     */
    private String remark;
    
    /**
     * User ID who is performing this update (for audit fields)
     */
    private Integer updatedBy;
}

