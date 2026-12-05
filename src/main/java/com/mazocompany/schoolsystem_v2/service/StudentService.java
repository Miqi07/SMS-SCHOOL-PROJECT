
package com.mazocompany.schoolsystem_v2.service;

import com.mazocompany.schoolsystem_v2.dto.StudentRecords;
import com.mazocompany.schoolsystem_v2.entity.School;
import com.mazocompany.schoolsystem_v2.entity.Student;
import com.mazocompany.schoolsystem_v2.repository.SchoolRepository;
import com.mazocompany.schoolsystem_v2.repository.StudentRepository;
import com.mazocompany.schoolsystem_v2.security.CurrentSchoolProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Year;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final SchoolRepository schoolRepository;
    private final ModelMapper modelMapper;
    private final CurrentSchoolProvider currentSchoolProvider;

    public StudentService(
            StudentRepository studentRepository,
            SchoolRepository schoolRepository,
            ModelMapper modelMapper,
            CurrentSchoolProvider currentSchoolProvider) {

        this.studentRepository = studentRepository;
        this.schoolRepository = schoolRepository;
        this.modelMapper = modelMapper;
        this.currentSchoolProvider = currentSchoolProvider;
    }

    @Transactional(readOnly = true)
    public Page<Student> searchForCurrentSchool(
            String query,
            String className,
            String status,
            Pageable pageable
    ) {
        UUID schoolId = currentSchoolProvider.getSchoolId();

        return studentRepository.searchForSchool(
                schoolId,
                query,
                className,
                status,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public long countForCurrentSchool() {
        UUID schoolId = currentSchoolProvider.getSchoolId();
        return studentRepository.countBySchool_Id(schoolId);
    }

    @Transactional(readOnly = true)
    public long countByStatusForCurrentSchool(String status) {
        UUID schoolId = currentSchoolProvider.getSchoolId();

        return studentRepository.countBySchool_IdAndStatus(
                schoolId,
                status
        );
    }
    @Transactional
    public Student save(StudentRecords studentRecord) {

        UUID schoolId = currentSchoolProvider.getSchoolId();

        School school = schoolRepository.getReferenceById(schoolId);

        Student student = modelMapper.map(
                studentRecord,
                Student.class
        );

        // Ownership comes from the authenticated account, never the request.
        student.setSchool(school);

        studentRepository.saveAndFlush(student);

        String admissionNumber = String.format(
                "ADM-%d-%05d",
                Year.now().getValue(),
                student.getId()
        );

        student.setAdmissionNumber(admissionNumber);

        return studentRepository.save(student);
    }

    @Transactional(readOnly = true)
    public List<Student> returnAll() {

        UUID schoolId = currentSchoolProvider.getSchoolId();

        return studentRepository.findAllBySchool_IdOrderByFullNameAsc(
                schoolId
        );
    }

    @Transactional(readOnly = true)
    public Student findStudentById(Long id) {

        UUID schoolId = currentSchoolProvider.getSchoolId();

        return studentRepository.findByIdAndSchool_Id(id, schoolId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"
                ));
    }

    @Transactional
    public Student updateStudentStatus(Long id, String newStatus) {

        UUID schoolId = currentSchoolProvider.getSchoolId();

        String status = newStatus == null
                ? ""
                : newStatus.trim().toUpperCase();

        if (!Set.of("ACCEPTED", "REJECTED").contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be ACCEPTED or REJECTED."
            );
        }

        Student student = studentRepository
                .findByIdAndSchool_Id(id, schoolId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found."
                ));

        if (!"PENDING".equals(student.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This admission has already received a decision."
            );
        }

        student.setStatus(status);

        return studentRepository.save(student);
    }
}
