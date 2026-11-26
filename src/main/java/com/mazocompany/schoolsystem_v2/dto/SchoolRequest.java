
package com.mazocompany.schoolsystem_v2.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SchoolRequest(

        @NotBlank(message = "School name is required")
        @Size(max = 150)
        String name,

        @NotBlank(message = "School email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 150)
        String contactEmail,

        @NotBlank(message = "School phone number is required")
        @Size(max = 30)
        String phoneNumber,

        @Size(max = 255)
        String address

) {
}