package com.pratik.ems.dto;

import com.pratik.ems.entity.Employee;
import com.pratik.ems.repository.DepartmentHeadcount;

import java.math.BigDecimal;
import java.util.List;

public class DashboardStats {

    private final long totalEmployees;
    private final long totalDepartments;
    private final BigDecimal monthlyPayroll;
    private final BigDecimal averageSalary;
    private final long maxHeadcount;
    private final List<DepartmentHeadcount> headcount;
    private final List<Employee> recentJoiners;

    public DashboardStats(long totalEmployees, long totalDepartments, BigDecimal monthlyPayroll,
                          BigDecimal averageSalary, long maxHeadcount,
                          List<DepartmentHeadcount> headcount, List<Employee> recentJoiners) {
        this.totalEmployees = totalEmployees;
        this.totalDepartments = totalDepartments;
        this.monthlyPayroll = monthlyPayroll;
        this.averageSalary = averageSalary;
        this.maxHeadcount = maxHeadcount;
        this.headcount = headcount;
        this.recentJoiners = recentJoiners;
    }

    public long getTotalEmployees() {
        return totalEmployees;
    }

    public long getTotalDepartments() {
        return totalDepartments;
    }

    public BigDecimal getMonthlyPayroll() {
        return monthlyPayroll;
    }

    public BigDecimal getAverageSalary() {
        return averageSalary;
    }

    public long getMaxHeadcount() {
        return maxHeadcount;
    }

    public List<DepartmentHeadcount> getHeadcount() {
        return headcount;
    }

    public List<Employee> getRecentJoiners() {
        return recentJoiners;
    }
}
