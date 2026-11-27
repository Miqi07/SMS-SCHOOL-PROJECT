package com.mazocompany.schoolsystem_v2.repository;

import com.mazocompany.schoolsystem_v2.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findAllBySchool_IdOrderByFullNameAsc(UUID schoolId);
    Optional<Student> findByIdAndSchool_Id(Long id, UUID schoolId);
}
