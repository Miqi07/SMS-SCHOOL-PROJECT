
package com.mazocompany.schoolsystem_v2.repository;

import com.mazocompany.schoolsystem_v2.entity.SchoolUser;
import com.mazocompany.schoolsystem_v2.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SchoolUserRepository
        extends JpaRepository<SchoolUser, UUID> {

    boolean existsBySchool_IdAndRole(UUID schoolId, UserRole role);

    @Query("""
            SELECT u FROM SchoolUser u
            WHERE LOWER(u.email) = LOWER(:email)
            """)
    Optional<SchoolUser> findByEmailIgnoreCase(
            @Param("email") String email
    );
    // Optional<SchoolUser> findByEmailIgnoreCase(String email);  they are the same
}
