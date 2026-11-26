
package com.mazocompany.schoolsystem_v2.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
//What we receive
public record CreateSchoolUserRequest(

        @NotBlank(message = "Full name is required")
        @Size(max = 150)
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email")
        @Size(max = 254)
        String email,

        @Size(max = 30)
        String phoneNumber,

        @NotBlank(message = "Password is required")
        @Size(min = 12, message = "Password must have at least 12 characters")
        String password

) {}
