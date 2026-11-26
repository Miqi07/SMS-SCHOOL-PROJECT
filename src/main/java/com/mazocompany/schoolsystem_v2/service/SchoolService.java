
package com.mazocompany.schoolsystem_v2.service;

import com.mazocompany.schoolsystem_v2.dto.SchoolRequest;
import com.mazocompany.schoolsystem_v2.dto.SchoolResponse;
import com.mazocompany.schoolsystem_v2.entity.School;
import com.mazocompany.schoolsystem_v2.repository.SchoolRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class SchoolService {

    private final SchoolRepository schoolRepository;

    public SchoolService(SchoolRepository schoolRepository) {
        this.schoolRepository = schoolRepository;
    }

    public SchoolResponse createSchool(SchoolRequest request) {

        School school = new School(
                request.name(),
                request.contactEmail(),
                request.phoneNumber(),
                request.address()
        );

        School savedSchool = schoolRepository.save(school);

        return mapToResponse(savedSchool);
    }

    public List<SchoolResponse> getAllSchools() {

        return schoolRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public SchoolResponse getSchoolById(UUID id) {

        School school = schoolRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "School not found"
                ));

        return mapToResponse(school);
    }

    private SchoolResponse mapToResponse(School school) {

        return new SchoolResponse(
                school.getId(),
                school.getName(),
                school.getContactEmail(),
                school.getPhoneNumber(),
                school.getAddress(),
                school.getStatus(),
                school.getCreatedAt()
        );
    }
}