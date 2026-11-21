package com.schoolsystem_v2.service;


import com.schoolsystem_v2.DTO.StudentRecords;
import com.schoolsystem_v2.entity.Student;
import com.schoolsystem_v2.repository.StudentRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service

public class StudentService {


    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;

    }


    public void save(StudentRecords studentRecord) {
        Student student = new Student();

        student.setName(studentRecord.getName());
        student.setGender(studentRecord.getGender());
        student.setClassName(studentRecord.getClassName());
        student.setDateOFBirth(studentRecord.getDateOfBirth());
        student.setGuardianName(studentRecord.getGuardianName());
        student.setGuardianPhone(studentRecord.getGuardianPhone());

        studentRepository.save(student);
    }

    public List<Student> returnAll() {
        return studentRepository.findAll(Sort.by("Name"));
    }
}
