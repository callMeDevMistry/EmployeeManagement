package com.practice.employeemanagement.dto;

import com.practice.employeemanagement.model.Employee;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDTO {

    private Long employeeCode;

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;

    @NotNull(message = "Department is required")
    private Employee.Department department;

    @NotNull(message = "Manager is required")
    private Employee.Manager manager;

    @NotNull(message = "Joining date is required")
    private LocalDateTime joiningDate;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Phone number should be valid and contain 10-15 digits")
    private String phoneNumber;

    private boolean softDeleted = false;

    private Integer softDeleteAttempts;

    private LocalDateTime softDeletedAt;
}