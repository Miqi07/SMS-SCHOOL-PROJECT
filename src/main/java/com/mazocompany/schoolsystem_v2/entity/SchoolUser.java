
package com.mazocompany.schoolsystem_v2.entity;

import com.mazocompany.schoolsystem_v2.enums.UserRole;
import com.mazocompany.schoolsystem_v2.enums.UserStatus;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Entity
@Table(name = "school_users")
public class SchoolUser {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    @Column(nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(length = 30)
    private String phoneNumber;

    @Column(nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserStatus status = UserStatus.PENDING_ACTIVATION;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected SchoolUser() {
        // Required by JPA
    }

    public SchoolUser(
            School school,
            String fullName,
            String email,
            String phoneNumber,
            String passwordHash,
            UserRole role
    ) {
        this.school = school;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public void activate() {
        this.status = UserStatus.ACTIVE;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        if (status == null) {
            status = UserStatus.PENDING_ACTIVATION;
        }
    }

}