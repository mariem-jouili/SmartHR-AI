package com.smarthr.hrdataservice.controller;

import com.smarthr.hrdataservice.dto.DepartmentDTO;
import com.smarthr.hrdataservice.service.DepartmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class DepartmentController {

    private final DepartmentService departmentService;

    // GET all departments
    @GetMapping
    public List<DepartmentDTO> getAllDepartments() {

        return departmentService.getAllDepartments();
    }

    // GET department by ID
    @GetMapping("/{id}")
    public DepartmentDTO getDepartmentById(
            @PathVariable Long id) {

        return departmentService.getDepartmentById(id);
    }

    // POST create department
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentDTO createDepartment(
            @Valid @RequestBody DepartmentDTO dto) {

        return departmentService.createDepartment(dto);
    }

    // PUT update department
    @PutMapping("/{id}")
    public DepartmentDTO updateDepartment(
            @PathVariable Long id,
            @Valid @RequestBody DepartmentDTO dto) {

        return departmentService.updateDepartment(id, dto);
    }

    // DELETE department
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDepartment(@PathVariable Long id) {

        departmentService.deleteDepartment(id);
    }
}