package com.smarthr.hrdataservice.mapper;

import com.smarthr.hrdataservice.dto.EmployeeDTO;
import com.smarthr.hrdataservice.entity.Department;
import com.smarthr.hrdataservice.entity.Employee;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public EmployeeDTO toDTO(Employee employee) {

        return new EmployeeDTO(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getPosition(),
                employee.getSalary(),
                employee.getLeaveBalance(),
                employee.getDepartment().getId(),
                employee.getDepartment().getName()
        );
    }

    public Employee toEntity(
            EmployeeDTO dto,
            Department department) {

        Employee employee = new Employee();

        updateEntity(dto, employee, department);

        return employee;
    }

    public void updateEntity(
            EmployeeDTO dto,
            Employee employee,
            Department department) {

        employee.setFirstName(dto.getFirstName());
        employee.setLastName(dto.getLastName());
        employee.setEmail(dto.getEmail());
        employee.setPosition(dto.getPosition());
        employee.setSalary(dto.getSalary());
        employee.setLeaveBalance(dto.getLeaveBalance());
        employee.setDepartment(department);
    }
}