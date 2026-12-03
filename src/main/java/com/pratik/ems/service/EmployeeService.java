package com.pratik.ems.service;

import com.pratik.ems.dto.EmployeeForm;
import com.pratik.ems.entity.Department;
import com.pratik.ems.entity.Employee;
import com.pratik.ems.exception.EmployeeNotFoundException;
import com.pratik.ems.exception.FormFieldException;
import com.pratik.ems.repository.DepartmentRepository;
import com.pratik.ems.repository.EmployeeRepository;
import com.pratik.ems.specification.EmployeeSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class EmployeeService {

    private static final int MINIMUM_AGE = 18;
    private static final int CODE_ATTEMPTS = 20;

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeService(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    @Transactional(readOnly = true)
    public Page<Employee> search(String keyword, Long departmentId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, Sort.by("fullName").ascending());
        return employeeRepository.findAll(EmployeeSpecifications.matches(keyword, departmentId), pageable);
    }

    @Transactional(readOnly = true)
    public Employee getById(Long id) {
        return employeeRepository.findWithDepartmentById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public EmployeeForm getForm(Long id) {
        Employee employee = getById(id);
        EmployeeForm form = new EmployeeForm();
        form.setFullName(employee.getFullName());
        form.setFatherName(employee.getFatherName());
        form.setDateOfBirth(employee.getDateOfBirth());
        form.setSalary(employee.getSalary());
        form.setAddress(employee.getAddress());
        form.setPhone(employee.getPhone());
        form.setEmail(employee.getEmail());
        form.setEducation(employee.getEducation());
        form.setDesignation(employee.getDesignation());
        form.setDepartmentId(employee.getDepartment().getId());
        return form;
    }

    @Transactional
    public Employee create(EmployeeForm form) {
        validateAge(form.getDateOfBirth());

        String email = form.getEmail().trim();
        if (employeeRepository.existsByEmailIgnoreCase(email)) {
            throw new FormFieldException("email", "An employee with this email already exists");
        }
        if (employeeRepository.existsByAadhaarNumber(form.getAadhaarNumber())) {
            throw new FormFieldException("aadhaarNumber", "An employee with this Aadhaar number already exists");
        }

        Department department = findDepartment(form.getDepartmentId());

        Employee employee = new Employee();
        employee.setEmpCode(generateEmpCode());
        employee.setAadhaarNumber(form.getAadhaarNumber());
        applyEditableFields(employee, form, department);
        return employeeRepository.save(employee);
    }

    @Transactional
    public Employee update(Long id, EmployeeForm form) {
        Employee employee = getById(id);
        validateAge(form.getDateOfBirth());

        String email = form.getEmail().trim();
        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new FormFieldException("email", "Another employee already uses this email");
        }

        Department department = findDepartment(form.getDepartmentId());
        applyEditableFields(employee, form, department);
        return employeeRepository.save(employee);
    }

    @Transactional
    public void delete(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException(id);
        }
        employeeRepository.deleteById(id);
    }

    private void applyEditableFields(Employee employee, EmployeeForm form, Department department) {
        employee.setFullName(form.getFullName().trim());
        employee.setFatherName(form.getFatherName().trim());
        employee.setDateOfBirth(form.getDateOfBirth());
        employee.setSalary(form.getSalary());
        employee.setAddress(form.getAddress().trim());
        employee.setPhone(form.getPhone().trim());
        employee.setEmail(form.getEmail().trim());
        employee.setEducation(form.getEducation());
        employee.setDesignation(form.getDesignation().trim());
        employee.setDepartment(department);
    }

    private void validateAge(LocalDate dateOfBirth) {
        if (Period.between(dateOfBirth, LocalDate.now()).getYears() < MINIMUM_AGE) {
            throw new FormFieldException("dateOfBirth", "Employee must be at least " + MINIMUM_AGE + " years old");
        }
    }

    private Department findDepartment(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new FormFieldException("departmentId", "Selected department does not exist"));
    }

    /** Six random digits after the EMP prefix, re-rolled until the code is unused. */
    private String generateEmpCode() {
        for (int attempt = 0; attempt < CODE_ATTEMPTS; attempt++) {
            String code = "EMP" + (100000 + ThreadLocalRandom.current().nextInt(900000));
            if (!employeeRepository.existsByEmpCode(code)) {
                return code;
            }
        }
        throw new IllegalStateException("Could not generate a unique employee code");
    }
}
