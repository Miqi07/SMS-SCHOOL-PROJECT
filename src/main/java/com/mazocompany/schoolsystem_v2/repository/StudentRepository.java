
package com.mazocompany.schoolsystem_v2.repository;

import com.mazocompany.schoolsystem_v2.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findAllBySchool_IdOrderByFullNameAsc(UUID schoolId);

    Optional<Student> findByIdAndSchool_Id(Long id, UUID schoolId);

    @Query("""
            SELECT student
            FROM Student student
            WHERE student.school.id = :schoolId
              AND (
                    :query IS NULL
                    OR :query = ''
                    OR LOWER(student.fullName)
                       LIKE LOWER(CONCAT('%', :query, '%'))
                    OR LOWER(COALESCE(student.admissionNumber, ''))
                       LIKE LOWER(CONCAT('%', :query, '%'))
              )
              AND (
                    :className IS NULL
                    OR :className = ''
                    OR student.className = :className
              )
              AND (
                    :status IS NULL
                    OR :status = ''
                    OR student.status = :status
              )
            """)
    Page<Student> searchForSchool(
            @Param("schoolId") UUID schoolId,
            @Param("query") String query,
            @Param("className") String className,
            @Param("status") String status,
            Pageable pageable
    );

    long countBySchool_Id(UUID schoolId);

    long countBySchool_IdAndStatus(UUID schoolId, String status);

    boolean existsBySchool_IdAndAdmissionNumber(
            UUID schoolId,
            String admissionNumber
    );
}
