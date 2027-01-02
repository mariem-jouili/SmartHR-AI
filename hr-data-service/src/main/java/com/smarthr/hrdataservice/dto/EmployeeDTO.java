package com.smarthr.hrdataservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDTO {

    private Long id;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email address")
    private String email;

    private String position;

    @PositiveOrZero(message = "Salary must be positive or zero")
    private BigDecimal salary;

    @PositiveOrZero(message = "Leave balance must be positive or zero")
    private Integer leaveBalance;

    @NotNull(message = "Department ID is required")
    private Long departmentId;

    private String departmentName;
}