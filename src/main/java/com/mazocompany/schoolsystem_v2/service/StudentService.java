
package com.mazocompany.schoolsystem_v2.service;

import com.mazocompany.schoolsystem_v2.dto.StudentRecords;
import com.mazocompany.schoolsystem_v2.entity.Student;
import com.mazocompany.schoolsystem_v2.repository.StudentRepository;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Year;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final ModelMapper modelMapper;

    public StudentService(
            StudentRepository studentRepository,
            ModelMapper modelMapper) {

        this.studentRepository = studentRepository;
        this.modelMapper = modelMapper;
    }

    @Transactional
    public Student save(StudentRecords studentRecord) {

        // Automatically map matching DTO fields to the entity.
        Student student = modelMapper.map(
                studentRecord,
                Student.class
        );

        // Generate database ID first.
        studentRepository.saveAndFlush(student);

        // Generate a unique admission number.
        String admissionNumber = String.format(
                "GL-%d-%05d",
                Year.now().getValue(),
                student.getId()
        );

        student.setAdmissionNumber(admissionNumber);

        return studentRepository.save(student);
    }


    @Transactional(readOnly = true)
    public List<Student> returnAll() {

        return studentRepository.findAll(
                Sort.by(Sort.Direction.ASC, "fullName")
        );
    }

    @Transactional(readOnly = true)
    public Optional<Student> findStudentById(Long id) {

        Optional<Student> student =
                Optional.of
                        (studentRepository.findById(id).orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND, "Student not found"
                                )));


        return student;

    }

    @Transactional
    public Student updateStudentStatus(Long id, String newStatus) {

        // Normalize the status received from the frontend.
        String status = newStatus == null
                ? ""   //if null true then "" or else trim and uppercase
                : newStatus.trim().toUpperCase();

        // Only these two decisions are allowed.
        if (!Set.of("ACCEPTED", "REJECTED").contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be ACCEPTED or REJECTED."
            );
        }

        // Find the student.
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found."
                ));

        // Only pending admissions can receive a decision.
        if (!"PENDING".equals(student.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This admission has already received a decision."
            );
        }

        // Update and save.
        student.setStatus(status);

        return studentRepository.save(student);
    }
}
