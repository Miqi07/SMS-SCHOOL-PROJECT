package com.mazocompany.schoolsystem_v2.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record StudentResponse(
        Long id,
        String admissionNumber,
        String fullName,
        LocalDate dateOfBirth,
        String gender,
        String className,
        String studyArrangement,
        String address,
        String guardianName,
        String guardianPhone,
        String guardianEmail,
        String emergencyContact,
        String status,
        LocalDateTime createdAt
) {
}