package com.pratik.ems.repository;

import com.pratik.ems.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {

    @Override
    @EntityGraph(attributePaths = "department")
    Page<Employee> findAll(Specification<Employee> spec, Pageable pageable);

    @EntityGraph(attributePaths = "department")
    Optional<Employee> findWithDepartmentById(Long id);

    @EntityGraph(attributePaths = "department")
    List<Employee> findTop5ByOrderByCreatedAtDesc();

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByAadhaarNumber(String aadhaarNumber);

    boolean existsByEmpCode(String empCode);

    boolean existsByDepartmentId(Long departmentId);

    /** Returns null when there are no employees. */
    @Query("select sum(e.salary) from Employee e")
    BigDecimal totalSalary();
}
