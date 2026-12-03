package com.pratik.ems.repository;

import com.pratik.ems.entity.Department;
import com.pratik.ems.entity.Employee;
import com.pratik.ems.specification.EmployeeSpecifications;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    private Department engineering;
    private Department finance;

    @BeforeEach
    void setUp() {
        engineering = entityManager.persist(new Department("Engineering"));
        finance = entityManager.persist(new Department("Finance"));

        entityManager.persist(employee("EMP100001", "Rohan Patil", "rohan@example.com", "200000000001", engineering));
        entityManager.persist(employee("EMP100002", "Sneha Kulkarni", "sneha@example.com", "200000000002", engineering));
        entityManager.persist(employee("EMP100003", "Vikram Chavan", "vikram@example.com", "200000000003", finance));
        entityManager.flush();
        entityManager.clear();
    }

    private Employee employee(String code, String name, String email, String aadhaar, Department department) {
        Employee e = new Employee();
        e.setEmpCode(code);
        e.setFullName(name);
        e.setFatherName("Father " + name);
        e.setDateOfBirth(LocalDate.of(1995, 5, 5));
        e.setSalary(new BigDecimal("50000.00"));
        e.setAddress("Test address");
        e.setPhone("9000000000");
        e.setEmail(email);
        e.setEducation("B.Tech");
        e.setDesignation("Developer");
        e.setAadhaarNumber(aadhaar);
        e.setDepartment(department);
        return e;
    }

    @Test
    void blankSearchReturnsEveryone() {
        Page<Employee> result = employeeRepository.findAll(EmployeeSpecifications.matches("", null), PageRequest.of(0, 10));

        assertEquals(3, result.getTotalElements());
    }

    @Test
    void keywordSearchIsCaseInsensitive() {
        Page<Employee> result = employeeRepository.findAll(EmployeeSpecifications.matches("ROHAN", null), PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
        assertEquals("Rohan Patil", result.getContent().get(0).getFullName());
    }

    @Test
    void departmentFilterNarrowsResults() {
        Page<Employee> result = employeeRepository.findAll(
                EmployeeSpecifications.matches(null, finance.getId()), PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
        assertEquals("Vikram Chavan", result.getContent().get(0).getFullName());
    }

    @Test
    void duplicateChecksIgnoreCaseAndSkipTheEmployeeBeingEdited() {
        assertTrue(employeeRepository.existsByEmailIgnoreCase("ROHAN@EXAMPLE.COM"));
        assertFalse(employeeRepository.existsByEmailIgnoreCase("nobody@example.com"));

        Long rohanId = employeeRepository.findAll().stream()
                .filter(e -> e.getEmail().equals("rohan@example.com"))
                .findFirst().orElseThrow().getId();
        assertFalse(employeeRepository.existsByEmailIgnoreCaseAndIdNot("rohan@example.com", rohanId));
    }

    @Test
    void headcountCountsEmployeesPerDepartment() {
        entityManager.persistAndFlush(new Department("Sales"));

        var rows = departmentRepository.headcountByDepartment();

        assertEquals(3, rows.size());
        assertEquals("Engineering", rows.get(0).getName());
        assertEquals(2L, rows.get(0).getTotal());
        assertEquals("Finance", rows.get(1).getName());
        assertEquals(1L, rows.get(1).getTotal());
        assertEquals("Sales", rows.get(2).getName());
        assertEquals(0L, rows.get(2).getTotal());
    }
}
