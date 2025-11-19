package com.employee.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.employee.entity.EmpChequeDetails;

@Repository
public interface EmpChequeDetailsRepository extends JpaRepository<EmpChequeDetails, Integer> {

	Optional<EmpChequeDetails> findByEmpChequeDetailsIdAndIsActive(Integer empChequeDetailsId, int isActive);

	/**
	 * Finds cheque details by employee ID.
	 * CORRECTED: Using @Query with correct field name 'empId' 
	 * instead of 'employee' to match the entity field.
	 */
	@Query("SELECT e FROM EmpChequeDetails e WHERE e.empId.emp_id = :empId")
	List<EmpChequeDetails> findByEmployeeEmpId(@Param("empId") int empId);
	
	/**
	 * Finds active cheque details by employee ID.
	 * CORRECTED: Using correct field name 'empId' instead of 'employee' 
	 * to match the entity field. The employee ID is accessed via empId.emp_id.
	 */
	@Query("SELECT e FROM EmpChequeDetails e WHERE e.empId.emp_id = :empId AND e.isActive = 1")
    List<EmpChequeDetails> findActiveChequesByEmpId(@Param("empId") Integer empId);
}