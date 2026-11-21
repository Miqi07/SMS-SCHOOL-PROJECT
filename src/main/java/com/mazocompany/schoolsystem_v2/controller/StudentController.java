package com.schoolsystem_v2.controller;

import com.schoolsystem_v2.DTO.StudentRecords;
import com.schoolsystem_v2.entity.Student;

import com.schoolsystem_v2.service.StudentService;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/students")


public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<String> SaveStudent(@Valid @RequestBody StudentRecords studentRecord) {

        studentService.save(studentRecord);
        return ResponseEntity.ok().body("Student has been saved successfully");
    }

    @GetMapping
    public ResponseEntity<List<Student>> findAll() {

        return ResponseEntity.ok(studentService.returnAll());
    }

}