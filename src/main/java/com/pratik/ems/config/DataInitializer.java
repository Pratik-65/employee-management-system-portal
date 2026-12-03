package com.pratik.ems.config;

import com.pratik.ems.dto.EmployeeForm;
import com.pratik.ems.entity.AppUser;
import com.pratik.ems.entity.Department;
import com.pratik.ems.entity.Role;
import com.pratik.ems.repository.AppUserRepository;
import com.pratik.ems.repository.DepartmentRepository;
import com.pratik.ems.repository.EmployeeRepository;
import com.pratik.ems.service.EmployeeService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Creates the two login accounts, a few departments and (optionally) sample employees
 * the first time the application starts against an empty database.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository appUserRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeService employeeService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin-password:Admin@123}")
    private String adminPassword;

    @Value("${app.hr-password:Hr@12345}")
    private String hrPassword;

    @Value("${app.seed-sample-data:true}")
    private boolean seedSampleData;

    public DataInitializer(AppUserRepository appUserRepository,
                           DepartmentRepository departmentRepository,
                           EmployeeRepository employeeRepository,
                           EmployeeService employeeService,
                           PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.employeeService = employeeService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createUserIfMissing("admin", adminPassword, Role.ADMIN);
        createUserIfMissing("hr", hrPassword, Role.HR);

        if (departmentRepository.count() == 0) {
            for (String name : List.of("Engineering", "Human Resources", "Finance", "Sales", "Operations")) {
                departmentRepository.save(new Department(name));
            }
        }

        if (seedSampleData && employeeRepository.count() == 0) {
            seedEmployees();
        }
    }

    private void createUserIfMissing(String username, String rawPassword, Role role) {
        if (!appUserRepository.existsByUsername(username)) {
            appUserRepository.save(new AppUser(username, passwordEncoder.encode(rawPassword), role));
        }
    }

    private void seedEmployees() {
        Long engineering = departmentId("Engineering");
        Long hr = departmentId("Human Resources");
        Long finance = departmentId("Finance");
        Long sales = departmentId("Sales");
        Long operations = departmentId("Operations");

        // Sample data only. Names, numbers and addresses are made up.
        employeeService.create(sample("Rohan Patil", "Sanjay Patil", LocalDate.of(1998, 4, 12), "62000",
                "12 Gandhi Road, Nashik", "9000000001", "rohan.patil@example.com",
                "B.Tech", "Software Engineer", engineering, "200000000001"));
        employeeService.create(sample("Sneha Kulkarni", "Anil Kulkarni", LocalDate.of(1996, 9, 3), "78000",
                "4 College Road, Pune", "9000000002", "sneha.kulkarni@example.com",
                "MCA", "Senior Developer", engineering, "200000000002"));
        employeeService.create(sample("Amit Deshmukh", "Prakash Deshmukh", LocalDate.of(1990, 1, 25), "95000",
                "27 MG Road, Mumbai", "9000000003", "amit.deshmukh@example.com",
                "MBA", "HR Manager", hr, "200000000003"));
        employeeService.create(sample("Priya Joshi", "Mahesh Joshi", LocalDate.of(1999, 11, 18), "41000",
                "9 Lake View, Nashik", "9000000004", "priya.joshi@example.com",
                "B.Com", "HR Executive", hr, "200000000004"));
        employeeService.create(sample("Vikram Chavan", "Ramesh Chavan", LocalDate.of(1988, 6, 30), "88000",
                "31 Station Road, Aurangabad", "9000000005", "vikram.chavan@example.com",
                "M.Tech", "Finance Analyst", finance, "200000000005"));
        employeeService.create(sample("Neha Pawar", "Dinesh Pawar", LocalDate.of(1994, 2, 14), "54000",
                "15 Market Street, Nashik", "9000000006", "neha.pawar@example.com",
                "BBA", "Sales Executive", sales, "200000000006"));
        employeeService.create(sample("Suresh More", "Bhaskar More", LocalDate.of(1985, 8, 8), "72000",
                "6 Temple Lane, Pune", "9000000007", "suresh.more@example.com",
                "BA", "Operations Lead", operations, "200000000007"));
        employeeService.create(sample("Anjali Shinde", "Vijay Shinde", LocalDate.of(2000, 5, 21), "36000",
                "18 Garden Colony, Nashik", "9000000008", "anjali.shinde@example.com",
                "BCA", "Junior Developer", engineering, "200000000008"));
    }

    private Long departmentId(String name) {
        return departmentRepository.findAllByOrderByNameAsc().stream()
                .filter(d -> d.getName().equals(name))
                .findFirst()
                .orElseThrow()
                .getId();
    }

    private EmployeeForm sample(String name, String father, LocalDate dob, String salary, String address,
                                String phone, String email, String education, String designation,
                                Long departmentId, String aadhaar) {
        EmployeeForm form = new EmployeeForm();
        form.setFullName(name);
        form.setFatherName(father);
        form.setDateOfBirth(dob);
        form.setSalary(new BigDecimal(salary));
        form.setAddress(address);
        form.setPhone(phone);
        form.setEmail(email);
        form.setEducation(education);
        form.setDesignation(designation);
        form.setDepartmentId(departmentId);
        form.setAadhaarNumber(aadhaar);
        return form;
    }
}
