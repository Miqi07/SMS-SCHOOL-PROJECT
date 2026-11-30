
package com.mazocompany.schoolsystem_v2.service;

import com.mazocompany.schoolsystem_v2.dto.StudentRecords;
import com.mazocompany.schoolsystem_v2.entity.School;
import com.mazocompany.schoolsystem_v2.entity.Student;
import com.mazocompany.schoolsystem_v2.repository.SchoolRepository;
import com.mazocompany.schoolsystem_v2.repository.StudentRepository;
import com.mazocompany.schoolsystem_v2.security.CurrentSchoolProvider;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.modelmapper.ModelMapper;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private SchoolRepository schoolRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private CurrentSchoolProvider currentSchoolProvider;

    @InjectMocks
    private StudentService studentService;

    private UUID schoolId;

    @BeforeEach
    void setUp() {
        schoolId = UUID.randomUUID();

        when(currentSchoolProvider.getSchoolId())
                .thenReturn(schoolId);
    }

    @Test
    void returnAllShouldOnlyFetchStudentsFromCurrentSchool() {

        when(studentRepository.findAllBySchool_IdOrderByFullNameAsc(schoolId))
                .thenReturn(List.of());

        studentService.returnAll();

        verify(studentRepository)
                .findAllBySchool_IdOrderByFullNameAsc(schoolId);

        verify(studentRepository, never()).findAll();
    }

    @Test
    void findStudentShouldUseCurrentSchoolId() {

        Student student = new Student();

        when(studentRepository.findByIdAndSchool_Id(1L, schoolId))
                .thenReturn(Optional.of(student));

        Student result = studentService.findStudentById(1L);

        assertNotNull(result);

        verify(studentRepository)
                .findByIdAndSchool_Id(1L, schoolId);

        verify(studentRepository, never()).findById(1L);
    }

    @Test
    void studentFromAnotherSchoolShouldNotBeAccessible() {

        when(studentRepository.findByIdAndSchool_Id(1L, schoolId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> studentService.findStudentById(1L)
        );

        assertEquals(404, exception.getStatusCode().value());

        verify(studentRepository)
                .findByIdAndSchool_Id(1L, schoolId);

        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void updateStatusShouldNotModifyStudentFromAnotherSchool() {

        when(studentRepository.findByIdAndSchool_Id(1L, schoolId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> studentService.updateStudentStatus(1L, "ACCEPTED")
        );

        assertEquals(404, exception.getStatusCode().value());

        verify(studentRepository)
                .findByIdAndSchool_Id(1L, schoolId);

        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void saveShouldAssignCurrentSchoolAsOwner() {

        School school = mock(School.class);
        Student student = new Student();

        when(schoolRepository.getReferenceById(schoolId))
                .thenReturn(school);

        when(modelMapper.map(any(StudentRecords.class), eq(Student.class)))
                .thenReturn(student);

        when(studentRepository.saveAndFlush(student))
                .thenAnswer(invocation -> {
                    Student saved = invocation.getArgument(0);
                    saved.setId(123L);
                    return saved;
                });

        when(studentRepository.save(student))
                .thenReturn(student);

        studentService.save(new StudentRecords());

        assertSame(school, student.getSchool());
        assertEquals("ADM-" + java.time.Year.now().getValue() + "-00123",
                student.getAdmissionNumber());

        verify(schoolRepository).getReferenceById(schoolId);
        verify(studentRepository).save(student);
    }
}
