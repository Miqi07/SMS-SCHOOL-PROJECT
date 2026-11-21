
package com.mazocompany.schoolsystem_v2.controller;

import com.mazocompany.schoolsystem_v2.DTO.StudentRecords;
import com.mazocompany.schoolsystem_v2.entity.Student;
import com.mazocompany.schoolsystem_v2.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping("/test")
    public ResponseEntity<StudentRecords> testStudent(
            @RequestBody StudentRecords studentRecord) {

        System.out.println("RECEIVED NAME: " + studentRecord.getFullName());
        System.out.println("RECEIVED GENDER: " + studentRecord.getGender());
        System.out.println("RECEIVED CLASS: " + studentRecord.getClassName());

        return ResponseEntity.ok(studentRecord);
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
    public ResponseEntity<List<Student>> findAll() {
        return ResponseEntity.ok(studentService.returnAll());
    }


    @GetMapping("/{id}")
    public ResponseEntity<Student> findStudentById(
            @PathVariable Long id) {

        Optional<Student> student =
                studentService.findStudentById(id);

        return student
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Student> updateStudentStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        Student updatedStudent = studentService.updateStudentStatus(
                id,
                request.get("status")
        );

        return ResponseEntity.ok(updatedStudent);
    }
}