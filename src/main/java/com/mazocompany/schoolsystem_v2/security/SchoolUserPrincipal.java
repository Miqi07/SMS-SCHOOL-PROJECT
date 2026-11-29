
package com.mazocompany.schoolsystem_v2.security;

import com.mazocompany.schoolsystem_v2.enums.UserRole;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public final class SchoolUserPrincipal implements UserDetails {

    private final UUID userId;
    private final UUID schoolId;
    private final String email;
    private final String passwordHash;
    private final UserRole role;

    public SchoolUserPrincipal(
            UUID userId,
            UUID schoolId,
            String email,
            String passwordHash,
            UserRole role
    ) {
        this.userId = userId;
        this.schoolId = schoolId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getSchoolId() {
        return schoolId;
    }

    public UserRole getRole() {
        return role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(
                new SimpleGrantedAuthority("ROLE_" + role.name())
        );
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
