package com.mazocompany.schoolsystem_v2.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class StudentRecords {

    @NotBlank(message = "Student full name is required")
    @Size(min = 2, max = 100, message = "Student name must be between 2 and 100 characters")
    private String fullName;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Gender is required")
    @Pattern(regexp = "(?i)Female|Male", message = "Select a valid gender")
    private String gender;

    @NotBlank(message = "Class is required")
    @Pattern(regexp = "S[1-6]", message = "Select a valid class from S1 to S6")
    private String className;

    @NotBlank(message = "Study arrangement is required")
    @Pattern(regexp = "(?i)DAY|BOARDING", message = "Select Day or Boarding")
    private String studyArrangement;

    @Size(max = 250, message = "Home address is too long")
    private String address;

    @NotBlank(message = "Parent or guardian name is required")
    @Size(min = 2, max = 100, message = "Guardian name must be between 2 and 100 characters")
    private String guardianName;

    @NotBlank(message = "Guardian phone number is required")
    @Size(min = 7, max = 20, message = "Enter a valid guardian phone number")
    private String guardianPhone;

    @Email(message = "Enter a valid email address")
    @Size(max = 100, message = "Email address is too long")
    private String guardianEmail;

    @Size(max = 20, message = "Emergency contact is too long")
    private String emergencyContact;
}