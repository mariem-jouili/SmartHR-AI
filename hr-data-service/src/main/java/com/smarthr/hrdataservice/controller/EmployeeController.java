package com.smarthr.hrdataservice.controller;

import com.smarthr.hrdataservice.dto.EmployeeDTO;
import com.smarthr.hrdataservice.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class EmployeeController {

    private final EmployeeService employeeService;

    // GET all employees
    @GetMapping
    public List<EmployeeDTO> getAllEmployees() {

        return employeeService.getAllEmployees();
    }

    // GET employee by ID
    @GetMapping("/{id}")
    public EmployeeDTO getEmployeeById(
            @PathVariable Long id) {

        return employeeService.getEmployeeById(id);
    }

    // POST create employee
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeDTO createEmployee(
            @Valid @RequestBody EmployeeDTO dto) {

        return employeeService.createEmployee(dto);
    }

    // PUT update employee
    @PutMapping("/{id}")
    public EmployeeDTO updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeDTO dto) {

        return employeeService.updateEmployee(id, dto);
    }

    // DELETE employee
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable Long id) {

        employeeService.deleteEmployee(id);
    }

    // GET employees by department ID
    @GetMapping("/department/{departmentId}")
    public List<EmployeeDTO> getEmployeesByDepartmentId(
            @PathVariable Long departmentId) {

        return employeeService
                .getEmployeesByDepartmentId(departmentId);
    }

    // GET employees by department name
    @GetMapping("/by-department")
    public List<EmployeeDTO> getEmployeesByDepartmentName(
            @RequestParam String name) {

        return employeeService
                .getEmployeesByDepartmentName(name);
    }

    // Search employees by first name
    @GetMapping("/search")
    public List<EmployeeDTO> searchEmployees(
            @RequestParam String firstName) {

        return employeeService.searchEmployees(firstName);
    }
}