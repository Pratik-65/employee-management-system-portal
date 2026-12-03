package com.pratik.ems.service;

import com.pratik.ems.entity.Department;
import com.pratik.ems.exception.BusinessRuleException;
import com.pratik.ems.repository.DepartmentHeadcount;
import com.pratik.ems.repository.DepartmentRepository;
import com.pratik.ems.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private static final int MAX_NAME_LENGTH = 80;

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional(readOnly = true)
    public List<Department> findAll() {
        return departmentRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public List<DepartmentHeadcount> listWithHeadcount() {
        return departmentRepository.headcountByDepartment();
    }

    @Transactional
    public Department create(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty()) {
            throw new BusinessRuleException("Department name is required");
        }
        if (clean.length() > MAX_NAME_LENGTH) {
            throw new BusinessRuleException("Department name can be at most " + MAX_NAME_LENGTH + " characters");
        }
        if (departmentRepository.existsByNameIgnoreCase(clean)) {
            throw new BusinessRuleException("A department named \"" + clean + "\" already exists");
        }
        return departmentRepository.save(new Department(clean));
    }

    @Transactional
    public void delete(Long id) {
        if (!departmentRepository.existsById(id)) {
            throw new BusinessRuleException("Department not found");
        }
        if (employeeRepository.existsByDepartmentId(id)) {
            throw new BusinessRuleException("This department still has employees. Move or remove them first.");
        }
        departmentRepository.deleteById(id);
    }
}
