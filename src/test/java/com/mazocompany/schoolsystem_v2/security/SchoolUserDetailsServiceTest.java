package com.mazocompany.schoolsystem_v2.security;

import com.mazocompany.schoolsystem_v2.entity.School;
import com.mazocompany.schoolsystem_v2.entity.SchoolUser;
import com.mazocompany.schoolsystem_v2.enums.SchoolStatus;
import com.mazocompany.schoolsystem_v2.enums.UserRole;
import com.mazocompany.schoolsystem_v2.enums.UserStatus;
import com.mazocompany.schoolsystem_v2.repository.SchoolUserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SchoolUserDetailsServiceTest {

    @Mock
    private SchoolUserRepository schoolUserRepository;

    @InjectMocks
    private SchoolUserDetailsService schoolUserDetailsService;

    private School school;
    private SchoolUser user;

    @BeforeEach
    void setUp() {
        school = mock(School.class);
        user = mock(SchoolUser.class);
    }

    @Test
    void activeUserFromActiveSchoolShouldLoadSuccessfully() {
        when(user.getSchool()).thenReturn(school);
        when(user.getStatus()).thenReturn(UserStatus.ACTIVE);
        when(school.getStatus()).thenReturn(SchoolStatus.ACTIVE);
        when(user.getId()).thenReturn(UUID.randomUUID());
        when(school.getId()).thenReturn(UUID.randomUUID());
        when(user.getEmail()).thenReturn("admin@school.com");
        when(user.getPasswordHash()).thenReturn("encoded-password");
        when(user.getRole()).thenReturn(UserRole.SCHOOL_ADMIN);

        when(schoolUserRepository.findByEmailIgnoreCase("admin@school.com"))
                .thenReturn(Optional.of(user));

        SchoolUserPrincipal principal =
                (SchoolUserPrincipal) schoolUserDetailsService.loadUserByUsername("admin@school.com");

        assertEquals("admin@school.com", principal.getUsername());
        assertEquals(UserRole.SCHOOL_ADMIN, principal.getRole());
        assertEquals("encoded-password", principal.getPassword());
        assertNotNull(principal.getSchoolId());
        assertNotNull(principal.getUserId());
    }

    @Test
    void unknownEmailShouldBeRejected() {
        when(schoolUserRepository.findByEmailIgnoreCase("unknown@school.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> schoolUserDetailsService.loadUserByUsername("unknown@school.com")
        );
    }

    @Test
    void pendingUserShouldBeRejected() {
        when(schoolUserRepository.findByEmailIgnoreCase("admin@school.com"))
                .thenReturn(Optional.of(user));
        when(user.getStatus()).thenReturn(UserStatus.PENDING_ACTIVATION);

        assertThrows(
                DisabledException.class,
                () -> schoolUserDetailsService.loadUserByUsername("admin@school.com")
        );
    }

    @Test
    void disabledUserShouldBeRejected() {
        when(schoolUserRepository.findByEmailIgnoreCase("admin@school.com"))
                .thenReturn(Optional.of(user));
        when(user.getStatus()).thenReturn(UserStatus.DISABLED);

        assertThrows(
                DisabledException.class,
                () -> schoolUserDetailsService.loadUserByUsername("admin@school.com")
        );
    }

    @Test
    void inactiveSchoolShouldBeRejected() {
        when(schoolUserRepository.findByEmailIgnoreCase("admin@school.com"))
                .thenReturn(Optional.of(user));
        when(user.getStatus()).thenReturn(UserStatus.ACTIVE);
        when(user.getSchool()).thenReturn(school);
        when(school.getStatus()).thenReturn(SchoolStatus.INACTIVE);

        assertThrows(
                DisabledException.class,
                () -> schoolUserDetailsService.loadUserByUsername("admin@school.com")
        );
    }
}
