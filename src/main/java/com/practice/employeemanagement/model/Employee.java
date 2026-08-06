package com.practice.employeemanagement.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long employeeCode;

    @NotNull(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Department is required")
    private Department department;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Manager is required")
    private Manager manager;

    @NotNull(message = "Joining date is required")
    private LocalDateTime joiningDate;

    @NotNull(message = "Email is required")
    @Email(message = "Email should be valid")
    @Column(unique = true)
    private String email;

    @NotNull(message = "Phone number is required")
    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Phone number should be valid and contain 10-15 digits")
    private String phoneNumber;

    @Builder.Default
    private Boolean softDeleted = false;

    @Builder.Default
    private Integer softDeleteAttempts = 0;

    private LocalDateTime softDeletedAt;

    public enum Department {
        HR, FINANCE, IT, MARKETING, OPERATIONS
    }

    public enum Manager {
        JOHN_DOVE, JANE_SMITH, ALICE_JOHNSON, BOB_WILLIAMS
    }
}
