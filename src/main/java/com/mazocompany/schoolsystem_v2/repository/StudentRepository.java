package com.mazocompany.schoolsystem_v2.repository;

import com.mazocompany.schoolsystem_v2.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

}
