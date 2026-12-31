package com.smarthr.hrdataservice.repository;

import com.smarthr.hrdataservice.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository
        extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmail(String email);

    List<Employee> findByDepartmentId(Long departmentId);

    List<Employee> findByDepartmentNameIgnoreCase(String name);

    List<Employee> findByFirstNameContainingIgnoreCase(String firstName);
}