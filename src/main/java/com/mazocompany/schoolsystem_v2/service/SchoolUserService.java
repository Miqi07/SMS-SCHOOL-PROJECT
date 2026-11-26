
package com.mazocompany.schoolsystem_v2.service;

import com.mazocompany.schoolsystem_v2.dto.CreateSchoolUserRequest;
import com.mazocompany.schoolsystem_v2.dto.SchoolUserResponse;
import com.mazocompany.schoolsystem_v2.entity.School;
import com.mazocompany.schoolsystem_v2.entity.SchoolUser;
import com.mazocompany.schoolsystem_v2.enums.UserRole;
import com.mazocompany.schoolsystem_v2.repository.SchoolRepository;
import com.mazocompany.schoolsystem_v2.repository.SchoolUserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

@Service
public class SchoolUserService {

    private final SchoolUserRepository schoolUserRepository;
    private final SchoolRepository schoolRepository;
    private final PasswordEncoder passwordEncoder;

    public SchoolUserService(
            SchoolUserRepository schoolUserRepository,
            SchoolRepository schoolRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.schoolUserRepository = schoolUserRepository;
        this.schoolRepository = schoolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public SchoolUserResponse createFirstSchoolAdmin(
            UUID schoolId,
            CreateSchoolUserRequest request
    ) {

        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "School not found"
                ));

        if (schoolUserRepository.existsBySchool_IdAndRole(
                schoolId, UserRole.SCHOOL_ADMIN)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This school already has an administrator"
            );

        }
        String normalizedEmail = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (schoolUserRepository
                .findByEmailIgnoreCase(normalizedEmail)
                .isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password exceeds the supported BCrypt length"
            );
        }

        String hashedPassword =
                passwordEncoder.encode(request.password());

        String normalizedPhone = request.phoneNumber() != null
                ? request.phoneNumber().trim()
                : null;

        SchoolUser user = new SchoolUser(
                school,
                request.fullName().trim(),
                normalizedEmail,
                normalizedPhone,
                hashedPassword,
                UserRole.SCHOOL_ADMIN
        );

        SchoolUser savedUser = schoolUserRepository.save(user);

        return mapToResponse(savedUser);
    }

    private SchoolUserResponse mapToResponse(SchoolUser user) {

        return new SchoolUserResponse(
                user.getId(),
                user.getSchool().getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
