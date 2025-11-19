package com.employee.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.employee.dto.WorkingInfoDTO;
import com.employee.entity.Employee;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    @Query("SELECT e FROM Employee e WHERE e.emp_id = :id AND e.is_active = :is_active")
    Optional<Employee> findByIdAndIs_active(@Param("id") Integer id, @Param("is_active") int is_active);
    
    Optional<Employee> findByTempPayrollId(String tempPayrollId);
    
    @Query("SELECT NEW com.employee.dto.WorkingInfoDTO(" +
               "c.campusName, " +         // campus
               "null AS building, " +     // building (still null)
               "CONCAT(re.first_name, ' ', re.last_name), " + // replacementEmployee
               "c.cmps_code, " +          // campusCode
               "CONCAT(m.first_name, ' ', m.last_name), " +   // manager
               "moh.mode_of_hiring_name, " + // modeOfHiring
               "c.cmps_type, " +             // campusType
               "wm.work_mode_type, " +       // workingMode
               "CONCAT(hb.first_name, ' ', hb.last_name), " + // hiredBy
               "ci.cityName, " +             // location
               "ja.join_type, " +            // joiningAs
               "emp.date_of_join" +          // joiningDate
               ") " +
               "FROM Employee emp " + 
               "LEFT JOIN emp.campus_id c " +
               "LEFT JOIN emp.join_type_id ja " +
               "LEFT JOIN emp.modeOfHiring_id moh " +
               "LEFT JOIN emp.workingMode_id wm " +
               "LEFT JOIN emp.employee_manager_id m " +
               "LEFT JOIN emp.employee_hired hb " +
               "LEFT JOIN emp.employee_replaceby_id re " +
               "LEFT JOIN c.city ci " +
               "WHERE emp.tempPayrollId = :payrollId")
    WorkingInfoDTO findWorkingInfoByPayrollId(@Param("payrollId") String payrollId);

    /**
     * Finds an employee by the 'payRollId' (camelCase) field.
     * This matches the 'payRollId' field in Employee.java
     */
    Optional<Employee> findByPayRollId(String payrollId);

    /**
     * Finds all employees by their active status.
     * CORRECTED: Using @Query to map the clean method name 
     * 'findByIsActive' to the database field 'is_active'.
     */
    @Query("SELECT e FROM Employee e WHERE e.is_active = :status")
    List<Employee> findByIsActive(@Param("status") int status);
    
    /**
     * Finds employees by employee type ID.
     * CORRECTED: Using @Query with correct field name 'employee_type_id' 
     * instead of 'employeeTypeId' to match the entity field.
     */
    @Query("SELECT e FROM Employee e WHERE e.employee_type_id.emp_type_id = :empTypeId")
    List<Employee> findByEmployeeTypeId(@Param("empTypeId") int empTypeId);
    
    /**
     * Finds employees by employee type ID and active status.
     * CORRECTED: Using @Query with correct field name 'employee_type_id' 
     * instead of 'employeeTypeId' to match the entity field.
     */
    @Query("SELECT e FROM Employee e WHERE e.employee_type_id.emp_type_id = :empTypeId AND e.is_active = :isActive")
    List<Employee> findByEmployeeTypeIdAndIsActive(@Param("empTypeId") int empTypeId, @Param("isActive") int isActive);
    
    /**
     * Checks if any employees in a specific campus have a specific department.
     * Used to validate that a department exists in a campus.
     */
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Employee e " +
           "WHERE e.campus_id.campusId = :campusId " +
           "AND e.department.department_id = :departmentId " +
           "AND e.is_active = 1")
    boolean existsByCampusIdAndDepartment(@Param("campusId") Integer campusId, @Param("departmentId") Integer departmentId);
    
    /**
     * Finds employee by primary mobile number.
     */
    @Query("SELECT e FROM Employee e WHERE e.primary_mobile_no = :mobileNo")
    Optional<Employee> findByPrimary_mobile_no(@Param("mobileNo") Long mobileNo);
    
    /**
     * Finds employee by primary mobile number excluding a specific employee ID.
     * Used to check uniqueness when updating an employee.
     */
    @Query("SELECT e FROM Employee e WHERE e.primary_mobile_no = :mobileNo AND e.emp_id != :empId")
    Optional<Employee> findByPrimary_mobile_noExcludingEmpId(@Param("mobileNo") Long mobileNo, @Param("empId") Integer empId);
    
    /**
     * Find maximum temp_payroll_id by campus code prefix
     * Used for generating next temp_payroll_id in Employee table
     * Format: TEMP{campusCode}{4-digit-number}
     */
    @Query("SELECT MAX(e.tempPayrollId) FROM Employee e WHERE e.tempPayrollId LIKE :keyPrefix")
    String findMaxTempPayrollIdByKey(@Param("keyPrefix") String keyPrefix);
    
    /**
     * Finds an active employee by designation and campus.
     * Used to automatically assign manager/reporting manager based on designation and campus.
     */
    @Query("SELECT e FROM Employee e " +
           "WHERE e.designation.designation_id = :designationId " +
           "AND e.campus_id.campusId = :campusId " +
           "AND e.is_active = 1 " +
           "ORDER BY e.emp_id ASC")
    List<Employee> findByDesignationIdAndCampusIdAndIsActive(
        @Param("designationId") Integer designationId, 
        @Param("campusId") Integer campusId
    );
    
    /**
     * ============================================
     * METHOD FOR: EmployeeSearchService
     * ============================================
     * Dynamic employee search with hierarchical filtering.
     * Used by EmployeeSearchService.searchEmployees() for dynamic employee search.
     * All parameters are optional - filters are combined with AND logic.
     * 
     * @param stateId Optional - filters by State (via Campus → City → District → State)
     * @param cityId Optional - filters by City (via Campus → City)
     * @param campusId Optional - filters by Campus
     * @param employeeTypeId Optional - filters by Employee Type
     * @param departmentId Optional - filters by Department
     * @param payrollId Optional - filters by Payroll ID (searches both temp_payroll_id and payroll_id)
     * @return List of active Employees matching ALL provided criteria
     */
    @Query(value = """
        SELECT e.* FROM sce_employee.sce_emp e
        LEFT JOIN sce_campus.sce_cmps c ON e.cmps_id = c.cmps_id
        LEFT JOIN sce_locations.sce_city ci ON c.city_id = ci.city_id
        LEFT JOIN sce_locations.sce_district d ON ci.district_id = d.district_id
        LEFT JOIN sce_locations.sce_state s ON d.state_id = s.state_id
        WHERE e.is_active = 1
        AND (:stateId IS NULL OR s.state_id = :stateId)
        AND (:cityId IS NULL OR ci.city_id = :cityId)
        AND (:campusId IS NULL OR c.cmps_id = :campusId)
        AND (:employeeTypeId IS NULL OR e.emp_type_id = :employeeTypeId)
        AND (:departmentId IS NULL OR e.department_id = :departmentId)
        AND (:payrollId IS NULL OR e.temp_payroll_id = :payrollId OR e.payroll_id = :payrollId)
        """, nativeQuery = true)
    List<Employee> searchEmployees(
        @Param("stateId") Integer stateId,
        @Param("cityId") Integer cityId,
        @Param("campusId") Integer campusId,
        @Param("employeeTypeId") Integer employeeTypeId,
        @Param("departmentId") Integer departmentId,
        @Param("payrollId") String payrollId
    );
}