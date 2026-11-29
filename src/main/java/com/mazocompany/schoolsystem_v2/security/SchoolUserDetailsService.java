
package com.mazocompany.schoolsystem_v2.security;

import com.mazocompany.schoolsystem_v2.entity.SchoolUser;
import com.mazocompany.schoolsystem_v2.enums.SchoolStatus;
import com.mazocompany.schoolsystem_v2.enums.UserStatus;
import com.mazocompany.schoolsystem_v2.repository.SchoolUserRepository;

import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SchoolUserDetailsService implements UserDetailsService {

    private final SchoolUserRepository schoolUserRepository;

    public SchoolUserDetailsService(
            SchoolUserRepository schoolUserRepository
    ) {
        this.schoolUserRepository = schoolUserRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {

        SchoolUser user = schoolUserRepository
                .findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Invalid email or password"
                ));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new DisabledException(
                    "Account is not active"
            );
        }

        if (user.getSchool().getStatus() != SchoolStatus.ACTIVE) {
            throw new DisabledException(
                    "School account is inactive"
            );
        }

        return new SchoolUserPrincipal(
                user.getId(),
                user.getSchool().getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getRole()
        );
    }
}
