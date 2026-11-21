package com.schoolsystem_v2.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
@Entity
@RequiredArgsConstructor
public class Student {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private long id;
    private String name;
    private LocalDate dateOFBirth;
    private String gender;
    private String className;
    private String guardianName;
    private String guardianPhone;




}