package com.pratik.ems.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class EmployeeForm {

    public static final List<String> EDUCATION_LEVELS = List.of(
            "BBA", "B.Tech", "BCA", "BA", "BSc", "B.Com",
            "MBA", "MCA", "MA", "M.Tech", "MSc", "PhD");

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Full name can be at most 100 characters")
    @Pattern(regexp = "^[A-Za-z][A-Za-z .'-]*$", message = "Name can contain only letters, spaces and . ' -")
    private String fullName;

    @NotBlank(message = "Father's name is required")
    @Size(max = 100, message = "Father's name can be at most 100 characters")
    @Pattern(regexp = "^[A-Za-z][A-Za-z .'-]*$", message = "Name can contain only letters, spaces and . ' -")
    private String fatherName;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateOfBirth;

    @NotNull(message = "Salary is required")
    @DecimalMin(value = "1.00", message = "Salary must be greater than zero")
    @Digits(integer = 10, fraction = 2, message = "Salary can have at most 10 digits and 2 decimals")
    private BigDecimal salary;

    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address can be at most 255 characters")
    private String address;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit mobile number")
    private String phone;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 120, message = "Email can be at most 120 characters")
    private String email;

    @NotBlank(message = "Select the highest education")
    private String education;

    @NotBlank(message = "Designation is required")
    @Size(max = 80, message = "Designation can be at most 80 characters")
    private String designation;

    @NotNull(message = "Select a department")
    private Long departmentId;

    @NotBlank(message = "Aadhaar number is required", groups = ValidationGroups.Create.class)
    @Pattern(regexp = "^[2-9]\\d{11}$", message = "Aadhaar must be 12 digits and cannot start with 0 or 1",
            groups = ValidationGroups.Create.class)
    private String aadhaarNumber;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getFatherName() {
        return fatherName;
    }

    public void setFatherName(String fatherName) {
        this.fatherName = fatherName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public String getAadhaarNumber() {
        return aadhaarNumber;
    }

    public void setAadhaarNumber(String aadhaarNumber) {
        this.aadhaarNumber = aadhaarNumber;
    }
}
