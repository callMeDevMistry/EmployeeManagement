package com.practice.employeemanagement.mapper;

import com.practice.employeemanagement.dto.EmployeeDTO;
import com.practice.employeemanagement.model.Employee;

public class EmployeeMapper {

    public static EmployeeDTO toDTO(Employee employee) {
        if (employee == null) {
            return null;
        }
        return EmployeeDTO.builder()
                .employeeCode(employee.getEmployeeCode())
                .fullName(employee.getFullName())
                .department(employee.getDepartment())
                .manager(employee.getManager())
                .joiningDate(employee.getJoiningDate())
                .email(employee.getEmail())
                .phoneNumber(employee.getPhoneNumber())
                .softDeleted(employee.getSoftDeleted())
                .softDeleteAttempts(employee.getSoftDeleteAttempts())
                .softDeletedAt(employee.getSoftDeletedAt())
                .build();
    }

    public static Employee toEntity(EmployeeDTO employeeDTO) {
        if (employeeDTO == null) {
            return null;
        }
        return Employee.builder()
                .employeeCode(employeeDTO.getEmployeeCode())
                .fullName(employeeDTO.getFullName())
                .department(employeeDTO.getDepartment())
                .manager(employeeDTO.getManager())
                .joiningDate(employeeDTO.getJoiningDate())
                .email(employeeDTO.getEmail())
                .phoneNumber(employeeDTO.getPhoneNumber())
                .softDeleted(employeeDTO.isSoftDeleted())
                .softDeleteAttempts(employeeDTO.getSoftDeleteAttempts() == null ? 0 : employeeDTO.getSoftDeleteAttempts())
                .softDeletedAt(employeeDTO.getSoftDeletedAt())
                .build();
    }
}
