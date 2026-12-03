package com.pratik.ems.service;

import com.pratik.ems.dto.DashboardStats;
import com.pratik.ems.repository.DepartmentHeadcount;
import com.pratik.ems.repository.DepartmentRepository;
import com.pratik.ems.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class DashboardService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public DashboardService(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStats getStats() {
        long employees = employeeRepository.count();
        long departments = departmentRepository.count();

        BigDecimal payroll = employeeRepository.totalSalary();
        if (payroll == null) {
            payroll = BigDecimal.ZERO;
        }
        BigDecimal average = employees == 0
                ? BigDecimal.ZERO
                : payroll.divide(BigDecimal.valueOf(employees), 2, RoundingMode.HALF_UP);

        List<DepartmentHeadcount> headcount = departmentRepository.headcountByDepartment();
        long max = headcount.stream().mapToLong(DepartmentHeadcount::getTotal).max().orElse(0L);

        return new DashboardStats(employees, departments, payroll, average, max,
                headcount, employeeRepository.findTop5ByOrderByCreatedAtDesc());
    }
}
