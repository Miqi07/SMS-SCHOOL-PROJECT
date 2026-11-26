
package com.mazocompany.schoolsystem_v2.controller;

import com.mazocompany.schoolsystem_v2.dto.SchoolRequest;
import com.mazocompany.schoolsystem_v2.dto.SchoolResponse;
import com.mazocompany.schoolsystem_v2.service.SchoolService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/schools")
public class SchoolController {

    private final SchoolService schoolService;

    public SchoolController(SchoolService schoolService) {
        this.schoolService = schoolService;
    }

    @PostMapping
    public ResponseEntity<SchoolResponse> createSchool(
            @Valid @RequestBody SchoolRequest request) {

        SchoolResponse response = schoolService.createSchool(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<SchoolResponse>> getAllSchools() {

        return ResponseEntity.ok(schoolService.getAllSchools());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SchoolResponse> getSchoolById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(schoolService.getSchoolById(id));
    }
}