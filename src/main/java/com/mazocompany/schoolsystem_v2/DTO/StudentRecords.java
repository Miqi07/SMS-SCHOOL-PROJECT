package com.schoolsystem_v2.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class StudentRecords {

    @NotBlank(message = "Name cannot be blank")
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    private String name;
    @NotNull(message = "DOB cannot be blank")
    private LocalDate dateOfBirth;
    @NotBlank(message = "Gender cannot be blank")
    private String gender;
    @NotBlank
    private String className;
    @NotBlank
    private String guardianName;
    @NotBlank
    private String guardianPhone;

}
