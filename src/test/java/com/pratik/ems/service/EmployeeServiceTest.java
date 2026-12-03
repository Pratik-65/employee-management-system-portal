package com.pratik.ems.service;

import com.pratik.ems.dto.EmployeeForm;
import com.pratik.ems.entity.Department;
import com.pratik.ems.entity.Employee;
import com.pratik.ems.exception.EmployeeNotFoundException;
import com.pratik.ems.exception.FormFieldException;
import com.pratik.ems.repository.DepartmentRepository;
import com.pratik.ems.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private EmployeeForm validForm() {
        EmployeeForm form = new EmployeeForm();
        form.setFullName("Rohan Patil");
        form.setFatherName("Sanjay Patil");
        form.setDateOfBirth(LocalDate.now().minusYears(25));
        form.setSalary(new BigDecimal("55000"));
        form.setAddress("12 Gandhi Road, Nashik");
        form.setPhone("9000000001");
        form.setEmail("rohan.patil@example.com");
        form.setEducation("B.Tech");
        form.setDesignation("Software Engineer");
        form.setDepartmentId(1L);
        form.setAadhaarNumber("234567890123");
        return form;
    }

    @Test
    void createGeneratesEmployeeCodeAndSavesDetails() {
        Department department = new Department("Engineering");
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Employee saved = employeeService.create(validForm());

        assertTrue(saved.getEmpCode().matches("EMP\\d{6}"));
        assertEquals("Rohan Patil", saved.getFullName());
        assertEquals("234567890123", saved.getAadhaarNumber());
        assertEquals(department, saved.getDepartment());
    }

    @Test
    void createRejectsDuplicateEmail() {
        when(employeeRepository.existsByEmailIgnoreCase("rohan.patil@example.com")).thenReturn(true);

        FormFieldException ex = assertThrows(FormFieldException.class, () -> employeeService.create(validForm()));

        assertEquals("email", ex.getField());
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void createRejectsEmployeesYoungerThanEighteen() {
        EmployeeForm form = validForm();
        form.setDateOfBirth(LocalDate.now().minusYears(17));

        FormFieldException ex = assertThrows(FormFieldException.class, () -> employeeService.create(form));

        assertEquals("dateOfBirth", ex.getField());
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void deleteThrowsWhenEmployeeDoesNotExist() {
        when(employeeRepository.existsById(9L)).thenReturn(false);

        assertThrows(EmployeeNotFoundException.class, () -> employeeService.delete(9L));
        verify(employeeRepository, never()).deleteById(any());
    }
}
