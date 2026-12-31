package com.smarthr.hrdataservice.mapper;

import com.smarthr.hrdataservice.dto.DepartmentDTO;
import com.smarthr.hrdataservice.entity.Department;
import org.springframework.stereotype.Component;

@Component
public class DepartmentMapper {

    public DepartmentDTO toDTO(Department department) {

        return new DepartmentDTO(
                department.getId(),
                department.getName(),
                department.getDescription()
        );
    }

    public Department toEntity(DepartmentDTO dto) {

        Department department = new Department();

        updateEntity(dto, department);

        return department;
    }

    public void updateEntity(
            DepartmentDTO dto,
            Department department) {

        department.setName(dto.getName());
        department.setDescription(dto.getDescription());
    }
}