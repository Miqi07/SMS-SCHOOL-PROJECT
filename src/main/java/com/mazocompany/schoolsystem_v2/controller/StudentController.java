package com.mazocompany.schoolsystem_v2.controller;

import com.mazocompany.schoolsystem_v2.dto.StudentRecords;
import com.mazocompany.schoolsystem_v2.dto.StudentResponse;
import com.mazocompany.schoolsystem_v2.entity.Student;
import com.mazocompany.schoolsystem_v2.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<String> saveStudent(
            @Valid @RequestBody StudentRecords studentRecord) {

        studentService.save(studentRecord);

        return ResponseEntity.ok(
                "Student has been saved successfully"
        );
    }

    @GetMapping
    public ResponseEntity<List<StudentResponse>> findAll() {

        List<StudentResponse> students = studentService.returnAll()
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(students);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> findStudentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                toResponse(studentService.findStudentById(id))
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<StudentResponse> updateStudentStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        Student updatedStudent = studentService.updateStudentStatus(
                id,
                request.get("status")
        );

        return ResponseEntity.ok(toResponse(updatedStudent));
    }

    private StudentResponse toResponse(Student student) {

        return new StudentResponse(
                student.getId(),
                student.getAdmissionNumber(),
                student.getFullName(),
                student.getDateOfBirth(),
                student.getGender(),
                student.getClassName(),
                student.getStudyArrangement(),
                student.getAddress(),
                student.getGuardianName(),
                student.getGuardianPhone(),
                student.getGuardianEmail(),
                student.getEmergencyContact(),
                student.getStatus(),
                student.getCreatedAt()
        );
    }
}