package com.smarthr.hrdataservice.service;

import com.smarthr.hrdataservice.dto.DepartmentDTO;
import com.smarthr.hrdataservice.entity.Department;
import com.smarthr.hrdataservice.mapper.DepartmentMapper;
import com.smarthr.hrdataservice.repository.DepartmentRepository;
import com.smarthr.hrdataservice.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentMapper departmentMapper;

    // READ: Get all departments
    @Transactional(readOnly = true)
    public List<DepartmentDTO> getAllDepartments() {

        return departmentRepository.findAll()
                .stream()
                .map(departmentMapper::toDTO)
                .toList();
    }

    // READ: Get department by ID
    @Transactional(readOnly = true)
    public DepartmentDTO getDepartmentById(Long id) {

        return departmentMapper.toDTO(findDepartment(id));
    }

    // CREATE
    public DepartmentDTO createDepartment(DepartmentDTO dto) {

        if (departmentRepository
                .findByNameIgnoreCase(dto.getName())
                .isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Department already exists"
            );
        }

        Department department = departmentMapper.toEntity(dto);

        return departmentMapper.toDTO(
                departmentRepository.save(department)
        );
    }

    // UPDATE
    public DepartmentDTO updateDepartment(
            Long id, DepartmentDTO dto) {

        Department department = findDepartment(id);

        departmentRepository.findByNameIgnoreCase(dto.getName())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Department name already exists"
                    );
                });

        departmentMapper.updateEntity(dto, department);

        return departmentMapper.toDTO(
                departmentRepository.save(department)
        );
    }

    // DELETE
    public void deleteDepartment(Long id) {

        Department department = findDepartment(id);

        if (!employeeRepository.findByDepartmentId(id).isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a department containing employees"
            );
        }

        departmentRepository.delete(department);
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