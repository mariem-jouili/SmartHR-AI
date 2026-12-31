package com.smarthr.hrdataservice.mcp;

import com.smarthr.hrdataservice.dto.EmployeeDTO;
import com.smarthr.hrdataservice.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class EmployeeTools {

    private final EmployeeService employeeService;

    @McpTool(
            name = "getAllEmployees",
            description = "Get all company employees with their positions, salaries, leave balances and departments"
    )
    public List<EmployeeDTO> getAllEmployees() {

        return employeeService.getAllEmployees();
    }

    @McpTool(
            name = "getEmployeeById",
            description = "Get employee details using the employee ID"
    )
    public EmployeeDTO getEmployeeById(
            @McpToolParam(
                    description = "The employee ID",
                    required = true
            ) Long id) {

        return employeeService.getEmployeeById(id);
    }

    @McpTool(
            name = "getEmployeesByDepartmentName",
            description = "Get employees belonging to a specific department, such as IT, HR, Finance or Marketing"
    )
    public List<EmployeeDTO> getEmployeesByDepartmentName(
            @McpToolParam(
                    description = "The department name",
                    required = true
            ) String departmentName) {

        return employeeService
                .getEmployeesByDepartmentName(departmentName);
    }

    @McpTool(
            name = "searchEmployees",
            description = "Search employees by first name and retrieve their details, including salary and remaining leave balance"
    )
    public List<EmployeeDTO> searchEmployees(
            @McpToolParam(
                    description = "The employee first name",
                    required = true
            ) String firstName) {

        return employeeService.searchEmployees(firstName);
    }
}