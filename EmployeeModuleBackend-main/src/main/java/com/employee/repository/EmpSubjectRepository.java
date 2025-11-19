package com.employee.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.employee.dto.CategoryInfoDTO;
import com.employee.entity.EmpSubject;

@Repository
public interface EmpSubjectRepository extends JpaRepository<EmpSubject, Integer> {
	
	
	@Query("SELECT NEW com.employee.dto.CategoryInfoDTO(" +
	           "null, " +                  // employeeTypeId
	           "null, " +                  // subjectId
	           "null, " +                  // departmentId
	           "null, " +                  // designationId
	           "et.emp_type, " +           // empTypeName
	           "COALESCE(s.subject_name, null), " +  // subjectName
	           "d.department_name, " +     // departmentName
	           "des.designation_name, " +  // designationName
	           "COALESCE(sub.agree_no_period, null)" +  // agreedPeriodsPerWeek
	       ") " +
	       "FROM Employee e " +
	       "JOIN e.employee_type_id et " +
	       "JOIN e.department d " +
	       "JOIN e.designation des " +
	       "LEFT JOIN EmpSubject sub ON sub.emp_id = e " +
	       "LEFT JOIN sub.subject_id s " +
	       "WHERE e.tempPayrollId = :payrollId " +
	       "AND e.is_active = 1 " +
	       "AND et.isActive = 1")
	List<CategoryInfoDTO> findCategoryInfoByPayrollId(@Param("payrollId") String payrollId);
	
	  @Query("SELECT es FROM EmpSubject es WHERE es.emp_id.emp_id = :empId AND es.is_active = 1")
	    List<EmpSubject> findActiveSubjectsByEmpId(@Param("empId") Integer empId);
}

