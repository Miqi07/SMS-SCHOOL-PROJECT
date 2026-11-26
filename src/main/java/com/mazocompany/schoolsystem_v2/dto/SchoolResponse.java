
package com.mazocompany.schoolsystem_v2.dto;

import com.mazocompany.schoolsystem_v2.enums.SchoolStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record SchoolResponse(
        UUID id,
        String name,
        String contactEmail,
        String phoneNumber,
        String address,
        SchoolStatus status,
        LocalDateTime createdAt
) {}