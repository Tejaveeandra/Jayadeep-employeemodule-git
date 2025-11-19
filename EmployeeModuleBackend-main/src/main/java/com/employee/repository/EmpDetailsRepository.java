package com.employee.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.employee.entity.EmpDetails;

@Repository
public interface EmpDetailsRepository extends JpaRepository<EmpDetails, Integer> {
	@Query("SELECT ed FROM EmpDetails ed WHERE ed.personal_email = :personalEmail")
	Optional<EmpDetails> findByPersonal_email(@Param("personalEmail") String personalEmail);
	
	@Query("SELECT ed FROM EmpDetails ed WHERE ed.adhaar_no = :adhaarNo")
	Optional<EmpDetails> findByAdhaar_no(@Param("adhaarNo") String adhaarNo);
	
	@Query("SELECT ed FROM EmpDetails ed WHERE ed.adhaar_no = :adhaarNo AND ed.employee_id.emp_id != :empId")
	Optional<EmpDetails> findByAdhaar_noExcludingEmpId(@Param("adhaarNo") String adhaarNo, @Param("empId") Integer empId);
	
	@Query("SELECT ed FROM EmpDetails ed WHERE ed.personal_email = :personalEmail AND ed.employee_id.emp_id != :empId")
	Optional<EmpDetails> findByPersonal_emailExcludingEmpId(@Param("personalEmail") String personalEmail, @Param("empId") Integer empId);
}

