
package com.mazocompany.schoolsystem_v2.dto;

import com.mazocompany.schoolsystem_v2.enums.UserRole;
import com.mazocompany.schoolsystem_v2.enums.UserStatus;

import java.time.LocalDateTime;
import java.util.UUID;
//What we return
public record SchoolUserResponse(
        UUID id,
        UUID schoolId,
        String fullName,
        String email,
        String phoneNumber,
        UserRole role,
        UserStatus status,
        LocalDateTime createdAt
) {}
