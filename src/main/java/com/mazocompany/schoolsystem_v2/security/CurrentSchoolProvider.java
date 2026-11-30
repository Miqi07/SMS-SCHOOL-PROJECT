
package com.mazocompany.schoolsystem_v2.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CurrentSchoolProvider {

    public UUID getSchoolId() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof SchoolUserPrincipal principal)) {
            throw new AccessDeniedException("Authenticated school account required");
        }

        return principal.getSchoolId();
    }
}
