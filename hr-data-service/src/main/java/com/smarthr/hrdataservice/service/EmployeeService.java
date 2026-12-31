package com.smarthr.hrdataservice.service;

import com.smarthr.hrdataservice.dto.EmployeeDTO;
import com.smarthr.hrdataservice.entity.Department;
import com.smarthr.hrdataservice.entity.Employee;
import com.smarthr.hrdataservice.mapper.EmployeeMapper;
import com.smarthr.hrdataservice.repository.DepartmentRepository;
import com.smarthr.hrdataservice.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;

    // READ: Get all employees
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getAllEmployees() {

        return employeeRepository.findAll()
                .stream()
                .map(employeeMapper::toDTO)
                .toList();
    }

    // READ: Get employee by ID
    @Transactional(readOnly = true)
    public EmployeeDTO getEmployeeById(Long id) {

        return employeeMapper.toDTO(findEmployee(id));
    }

    // CREATE
    public EmployeeDTO createEmployee(EmployeeDTO dto) {

        if (employeeRepository.findByEmail(dto.getEmail()).isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Employee email already exists"
            );
        }

        Department department = findDepartment(dto.getDepartmentId());

        Employee employee = employeeMapper.toEntity(dto, department);

        return employeeMapper.toDTO(
                employeeRepository.save(employee)
        );
    }

    // UPDATE
    public EmployeeDTO updateEmployee(Long id, EmployeeDTO dto) {

        Employee employee = findEmployee(id);

        employeeRepository.findByEmail(dto.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Employee email already exists"
                    );
                });

        Department department = findDepartment(dto.getDepartmentId());

        employeeMapper.updateEntity(dto, employee, department);

        return employeeMapper.toDTO(
                employeeRepository.save(employee)
        );
    }

    // DELETE
    public void deleteEmployee(Long id) {

        Employee employee = findEmployee(id);

        employeeRepository.delete(employee);
    }

    // Get employees by department ID
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getEmployeesByDepartmentId(
            Long departmentId) {

        return employeeRepository.findByDepartmentId(departmentId)
                .stream()
                .map(employeeMapper::toDTO)
                .toList();
    }

    // Get employees by department name
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getEmployeesByDepartmentName(
            String departmentName) {

        return employeeRepository
                .findByDepartmentNameIgnoreCase(departmentName)
                .stream()
                .map(employeeMapper::toDTO)
                .toList();
    }

    // Search employees by first name
    @Transactional(readOnly = true)
    public List<EmployeeDTO> searchEmployees(String firstName) {

        return employeeRepository
                .findByFirstNameContainingIgnoreCase(firstName)
                .stream()
                .map(employeeMapper::toDTO)
                .toList();
    }

    // Find employee or return 404
    private Employee findEmployee(Long id) {

        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee not found: " + id
                ));
    }

    // Find department or return 404
    private Department findDepartment(Long id) {

        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Department not found: " + id
                ));
    }
}