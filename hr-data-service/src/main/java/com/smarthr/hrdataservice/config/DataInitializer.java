package com.smarthr.hrdataservice.config;

import com.smarthr.hrdataservice.entity.Department;
import com.smarthr.hrdataservice.entity.Employee;
import com.smarthr.hrdataservice.repository.DepartmentRepository;
import com.smarthr.hrdataservice.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    @Override
    @Transactional
    public void run(String... args) {

        // Initialize only when both tables are empty
        if (departmentRepository.count() > 0
                || employeeRepository.count() > 0) {

            log.info("RH data already exists. Initialization skipped.");
            return;
        }

        // Create departments
        Department it = createDepartment(
                "IT", "Information Technology");

        Department hr = createDepartment(
                "HR", "Human Resources");

        Department finance = createDepartment(
                "Finance", "Financial Management");

        Department marketing = createDepartment(
                "Marketing", "Marketing and Communication");

        // IT employees
        createEmployee("Ahmed", "Ben Ali",
                "ahmed@example.com",
                "Software Engineer", "3500", 18, it);

        createEmployee("Mariam", "Trabelsi",
                "mariam@example.com",
                "Data Scientist", "4000", 15, it);

        createEmployee("Youssef", "Mansour",
                "youssef@example.com",
                "DevOps Engineer", "3800", 12, it);

        // HR employees
        createEmployee("Sarah", "Hamdi",
                "sarah@example.com",
                "HR Manager", "3200", 20, hr);

        createEmployee("Amine", "Salah",
                "amine@example.com",
                "Recruiter", "2400", 14, hr);

        createEmployee("Nour", "Gharbi",
                "nour@example.com",
                "HR Assistant", "1800", 22, hr);

        // Finance employees
        createEmployee("Mohamed", "Ayari",
                "mohamed@example.com",
                "Financial Analyst", "3000", 16, finance);

        createEmployee("Ines", "Jaziri",
                "ines@example.com",
                "Accountant", "2600", 19, finance);

        createEmployee("Sami", "Khelifi",
                "sami@example.com",
                "Finance Manager", "4500", 10, finance);

        // Marketing employees
        createEmployee("Lina", "Saidi",
                "lina@example.com",
                "Marketing Manager", "3300", 17, marketing);

        createEmployee("Omar", "Nasri",
                "omar@example.com",
                "Digital Marketer", "2500", 21, marketing);

        createEmployee("Salma", "Abidi",
                "salma@example.com",
                "Content Creator", "2200", 13, marketing);

        log.info("RH data initialized successfully!");
        log.info("Departments: {}", departmentRepository.count());
        log.info("Employees: {}", employeeRepository.count());
    }

    private Department createDepartment(
            String name, String description) {

        Department department = new Department();

        department.setName(name);
        department.setDescription(description);

        return departmentRepository.save(department);
    }

    private void createEmployee(
            String firstName,
            String lastName,
            String email,
            String position,
            String salary,
            Integer leaveBalance,
            Department department) {

        Employee employee = new Employee();

        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setEmail(email);
        employee.setPosition(position);
        employee.setSalary(new BigDecimal(salary));
        employee.setLeaveBalance(leaveBalance);
        employee.setDepartment(department);

        employeeRepository.save(employee);
    }
}