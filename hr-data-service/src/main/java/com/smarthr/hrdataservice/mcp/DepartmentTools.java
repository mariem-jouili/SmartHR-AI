package com.smarthr.hrdataservice.mcp;

import com.smarthr.hrdataservice.dto.DepartmentDTO;
import com.smarthr.hrdataservice.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DepartmentTools {

    private final DepartmentService departmentService;

    @McpTool(
            name = "getAllDepartments",
            description = "Get the list of all company departments"
    )
    public List<DepartmentDTO> getAllDepartments() {
        return departmentService.getAllDepartments();
    }

    @McpTool(
            name = "getDepartmentById",
            description = "Get department details using its ID"
    )
    public DepartmentDTO getDepartmentById(
            @McpToolParam(
                    description = "The department ID",
                    required = true
            ) Long id) {

        return departmentService.getDepartmentById(id);
    }
}
