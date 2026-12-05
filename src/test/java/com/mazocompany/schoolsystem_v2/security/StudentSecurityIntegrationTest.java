
package com.mazocompany.schoolsystem_v2.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class StudentSecurityIntegrationTest {

    private static final String PASSWORD = "TestPassword123!";

    private static final String SCHOOL_A_ADMIN =
            "admin-a@test-school.com";

    private static final String SCHOOL_B_ADMIN =
            "admin-b@test-school.com";

    private static final String SCHOOL_A_REGISTRAR =
            "registrar-a@test-school.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private UUID schoolAId;
    private UUID schoolBId;

    private long schoolAStudentId;
    private long schoolBStudentId;

    @BeforeEach
    void setUp() {
        schoolAId = UUID.randomUUID();
        schoolBId = UUID.randomUUID();

        insertSchool(schoolAId, "Test School A", "school-a@test.com");
        insertSchool(schoolBId, "Test School B", "school-b@test.com");

        insertUser(
                schoolAId,
                "School A Administrator",
                SCHOOL_A_ADMIN,
                "SCHOOL_ADMIN"
        );

        insertUser(
                schoolBId,
                "School B Administrator",
                SCHOOL_B_ADMIN,
                "SCHOOL_ADMIN"
        );

        // A registrar is deliberately not a SCHOOL_ADMIN.
        insertUser(
                schoolAId,
                "School A Registrar",
                SCHOOL_A_REGISTRAR,
                "REGISTRAR"
        );

        schoolAStudentId = insertStudent(
                schoolAId,
                "Student Belonging To School A",
                "ADM-TEST-A"
        );

        schoolBStudentId = insertStudent(
                schoolBId,
                "Student Belonging To School B",
                "ADM-TEST-B"
        );
    }

    @Test
    void schoolAAdministratorCanOnlySeeSchoolAStudents()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(get("/api/students").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].fullName")
                        .value("Student Belonging To School A"));
    }

    @Test
    void schoolBAdministratorCanOnlySeeSchoolBStudents()
            throws Exception {

        MockHttpSession session = login(SCHOOL_B_ADMIN);

        mockMvc.perform(get("/api/students").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].fullName")
                        .value("Student Belonging To School B"));
    }

    @Test
    void schoolACannotReadSchoolBStudent()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(
                        get("/api/students/{id}", schoolBStudentId)
                                .session(session)
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void schoolACannotUpdateSchoolBStudent()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(
                        patch("/api/students/{id}/status", schoolBStudentId)
                                .session(session)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"status":"ACCEPTED"}
                                        """)
                )
                .andExpect(status().isNotFound());

        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM students WHERE id = ?",
                String.class,
                schoolBStudentId
        );

        org.junit.jupiter.api.Assertions.assertEquals("PENDING", status);
    }

    @Test
    void unauthenticatedUserCannotAccessStudentApi()
            throws Exception {

        mockMvc.perform(get("/api/students"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void registrarCannotAccessSchoolAdminOnlyStudentApi()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_REGISTRAR);

        mockMvc.perform(get("/api/students").session(session))
                .andExpect(status().isForbidden());
    }

    @Test
    void postWithoutCsrfTokenIsRejected()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(
                        post("/api/students")
                                .session(session)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validStudentJson())
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void patchWithoutCsrfTokenIsRejected()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(
                        patch("/api/students/{id}/status", schoolAStudentId)
                                .session(session)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"status":"ACCEPTED"}
                                        """)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void authorizedPostWithCsrfTokenCreatesStudentForAuthenticatedSchool()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(
                        post("/api/students")
                                .session(session)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validStudentJson())
                )
                .andExpect(status().isOk());

        Integer count = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM students
                        WHERE school_id = ?
                          AND full_name = ?
                        """,
                Integer.class,
                schoolAId,
                "New Student From School A"
        );

        org.junit.jupiter.api.Assertions.assertEquals(1, count);
    }

    @Test
    void authorizedPatchWithCsrfTokenUpdatesOwnStudent()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(
                        patch("/api/students/{id}/status", schoolAStudentId)
                                .session(session)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"status":"ACCEPTED"}
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
    }


    @Test
    void schoolAdministratorCanOpenThymeleafStudentRegister()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(get("/school/students").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("school/student-register"))
                .andExpect(model().attributeExists(
                        "students",
                        "totalCount",
                        "pendingCount",
                        "acceptedCount",
                        "rejectedCount"
                ));
    }

    @Test
    void schoolBStudentRegisterShowsOnlySchoolBStudents()
            throws Exception {

        MockHttpSession session = login(SCHOOL_B_ADMIN);

        mockMvc.perform(get("/school/students").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("school/student-register"))
                .andExpect(model().attribute("students",
                        org.hamcrest.Matchers.hasSize(1)))
                .andExpect(content().string(containsString(
                        "Student Belonging To School B")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        containsString("Student Belonging To School A"))));
    }

    @Test
    void schoolAdministratorCanOpenThymeleafAdmissionForm()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(get("/school/admissions/new").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("school/admission-form"))
                .andExpect(model().attributeExists("studentRecords"));
    }

    @Test
    void registrarCannotOpenSchoolAdminThymeleafPages()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_REGISTRAR);

        mockMvc.perform(get("/school/students").session(session))
                .andExpect(status().isForbidden());
    }

    @Test
    void schoolAdministratorCanSubmitValidThymeleafAdmission()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(post("/school/admissions")
                        .session(session)
                        .with(csrf())
                        .param("fullName", "Thymeleaf Test Student")
                        .param("dateOfBirth", "2010-05-12")
                        .param("gender", "Male")
                        .param("className", "S2")
                        .param("studyArrangement", "DAY")
                        .param("address", "Kampala")
                        .param("guardianName", "Test Parent")
                        .param("guardianPhone", "+256700000004")
                        .param("guardianEmail", "parent@example.com")
                        .param("emergencyContact", "+256700000005"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/school/students"));

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM students WHERE school_id = ? AND full_name = ?",
                Integer.class,
                schoolAId,
                "Thymeleaf Test Student"
        );

        org.junit.jupiter.api.Assertions.assertEquals(1, count);
    }

    @Test
    void unauthenticatedUserCannotOpenThymeleafStudentRegister()
            throws Exception {

        mockMvc.perform(get("/school/students"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void schoolAdministratorCanOpenOwnThymeleafStudentProfile()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(get("/school/students/{id}", schoolAStudentId)
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("school/student-profile"))
                .andExpect(model().attributeExists("student"));
    }

    @Test
    void schoolAdministratorCannotOpenAnotherSchoolsThymeleafStudentProfile()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(get("/school/students/{id}", schoolBStudentId)
                        .session(session))
                .andExpect(status().isNotFound());
    }

    @Test
    void htmxRegisterFilterReturnsOnlyTheStudentTableFragment()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(get("/school/students/table")
                        .session(session)
                        .header("HX-Request", "true")
                        .param("q", "Belonging"))
                .andExpect(status().isOk())
                .andExpect(view().name(
                        "school/fragments/student-table :: registerResults"
                ))
                .andExpect(content().string(
                        containsString("id=\"registerResults\"")
                ))
                 .andExpect(model().attribute("students",
                        org.hamcrest.Matchers.hasSize(1)));
    }

    @Test
    void studentRegisterPaginationIsSchoolScopedAndPreservesFilters()
            throws Exception {

        // School A already has one student from setUp().
        // Add 20 more, giving School A 21 students.
        for (int i = 0; i < 20; i++) {
            insertStudent(
                    schoolAId,
                    String.format("Pagination Student %02d", i),
                    String.format("ADM-PAGE-A-%02d", i)
            );
        }

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(get("/school/students/table")
                        .session(session)
                        .header("HX-Request", "true")
                        .param("page", "1")
                        .param("className", "S1")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(view().name(
                        "school/fragments/student-table :: registerResults"
                ))
                .andExpect(model().attribute("students",
                        org.hamcrest.Matchers.hasSize(1)))
                .andExpect(model().attribute("className", "S1"))
                .andExpect(model().attribute("status", "PENDING"))
                .andExpect(model().attribute("studentPage",
                        org.hamcrest.Matchers.hasProperty("totalElements",
                                org.hamcrest.Matchers.is(21L))))
                .andExpect(content().string(
                        containsString("Page 2 of 2")
                ))
                .andExpect(content().string(
                        org.hamcrest.Matchers.not(
                                containsString("Student Belonging To School B")
                        )
                ));
    }

    @Test
    void studentRegisterAppliesSearchClassAndStatusFiltersTogether()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(get("/school/students/table")
                        .session(session)
                        .header("HX-Request", "true")
                        .param("q", "Belonging")
                        .param("className", "S1")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("students",
                        org.hamcrest.Matchers.hasSize(1)))
                .andExpect(model().attribute("q", "Belonging"))
                .andExpect(model().attribute("className", "S1"))
                .andExpect(model().attribute("status", "PENDING"));
    }

    @Test
    void normalRegisterFilterRequestReturnsACompletePage()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(get("/school/students/table")
                        .session(session)
                        .param("q", "Belonging"))
                .andExpect(status().isOk())
                .andExpect(view().name("school/student-register"))
                .andExpect(model().attributeExists(
                        "totalCount",
                        "pendingCount",
                        "acceptedCount",
                        "rejectedCount"
                ));
    }

    @Test
    void invalidThymeleafAdmissionIsRedisplayedWithValidationErrors()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(post("/school/admissions")
                        .session(session)
                        .with(csrf())
                        .param("fullName", "")
                        .param("dateOfBirth", "2010-05-12")
                        .param("gender", "Male")
                        .param("className", "S2")
                        .param("studyArrangement", "DAY")
                        .param("guardianName", "Test Parent")
                        .param("guardianPhone", "+256700000004"))
                .andExpect(status().isOk())
                .andExpect(view().name("school/admission-form"))
                .andExpect(model().attributeHasFieldErrors(
                        "studentRecords", "fullName"));
    }

    @Test
    void malformedDateOfBirthIsShownAsFriendlyFieldValidationError()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(post("/school/admissions")
                        .session(session)
                        .with(csrf())
                        .param("fullName", "Date Validation Student")
                        .param("dateOfBirth", "212112-12-02")
                        .param("gender", "Male")
                        .param("className", "S2")
                        .param("studyArrangement", "DAY")
                        .param("guardianName", "Test Parent")
                        .param("guardianPhone", "+256700000004"))
                .andExpect(status().isOk())
                .andExpect(view().name("school/admission-form"))
                .andExpect(model().attributeHasFieldErrors(
                        "studentRecords", "dateOfBirth"))
                .andExpect(content().string(containsString(
                        "Enter a valid date of birth")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        containsString("Failed to convert property value"))));
    }

    @Test
    void futureDateOfBirthIsRejectedByBeanValidation()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(post("/school/admissions")
                        .session(session)
                        .with(csrf())
                        .param("fullName", "Future Date Student")
                        .param("dateOfBirth", "2121-12-02")
                        .param("gender", "Male")
                        .param("className", "S2")
                        .param("studyArrangement", "DAY")
                        .param("guardianName", "Test Parent")
                        .param("guardianPhone", "+256700000004"))
                .andExpect(status().isOk())
                .andExpect(view().name("school/admission-form"))
                .andExpect(model().attributeHasFieldErrors(
                        "studentRecords", "dateOfBirth"))
                .andExpect(content().string(containsString(
                        "Date of birth must be in the past")));
    }

    @Test
    void thymeleafAdmissionFormIncludesCsrfProtection()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(get("/school/admissions/new").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        org.hamcrest.Matchers.containsString("name=\"_csrf\"")));
    }

    @Test
    void schoolAdmissionStatusPostWithoutCsrfTokenIsRejected()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(post("/school/students/{id}/status", schoolAStudentId)
                        .session(session)
                        .param("status", "ACCEPTED"))
                .andExpect(status().isForbidden());

        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM students WHERE id = ?",
                String.class,
                schoolAStudentId
        );

        org.junit.jupiter.api.Assertions.assertEquals("PENDING", status);
    }

    @Test
    void unauthenticatedUserCanOpenCustomLoginPage()
            throws Exception {

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(
                        org.hamcrest.Matchers.containsString("name=\"_csrf\"")));
    }

    @Test
    void unauthenticatedUserVisitingRootIsRedirectedToLogin()
            throws Exception {

        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void authenticatedSchoolAdministratorRootRedirectsToRegister()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(get("/").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/school/students"));
    }

    @Test
    void schoolAdministratorCanAcceptOwnPendingAdmissionFromProfile()
            throws Exception {

        MockHttpSession session = login(SCHOOL_A_ADMIN);

        mockMvc.perform(post("/school/students/{id}/status", schoolAStudentId)
                        .session(session)
                        .with(csrf())
                        .param("status", "ACCEPTED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(
                        "/school/students/" + schoolAStudentId));

         entityManager.flush();

        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM students WHERE id = ? AND school_id = ?",
                String.class,
                schoolAStudentId,
                schoolAId
        );

        org.junit.jupiter.api.Assertions.assertEquals("ACCEPTED", status);
    }

    private MockHttpSession login(String email) throws Exception {

        MvcResult result = mockMvc.perform(
                        formLogin()
                                .user(email)
                                .password(PASSWORD)

                )

                .andExpect(authenticated())
                .andReturn();

        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private void insertSchool(
            UUID id,
            String name,
            String email
    ) {
        jdbcTemplate.update(
                """
                        INSERT INTO schools (
                            id, name, contact_email, phone_number,
                            address, status, created_at
                        )
                        VALUES (?, ?, ?, ?, ?, 'ACTIVE', CURRENT_TIMESTAMP)
                        """,
                id,
                name,
                email,
                "+256700000001",
                "Test Address"
        );
    }

    private void insertUser(
            UUID schoolId,
            String fullName,
            String email,
            String role
    ) {
        jdbcTemplate.update(
                """
                        INSERT INTO school_users (
                            id, school_id, full_name, email,
                            phone_number, password_hash, role,
                            status, created_at
                        )
                        VALUES (?, ?, ?, ?, ?, ?, ?, 'ACTIVE', CURRENT_TIMESTAMP)
                        """,
                UUID.randomUUID(),
                schoolId,
                fullName,
                email,
                "+256700000002",
                passwordEncoder.encode(PASSWORD),
                role
        );
    }

    private long insertStudent(
            UUID schoolId,
            String fullName,
            String admissionNumber
    ) {
        jdbcTemplate.update(
                """
                        INSERT INTO students (
                            school_id, admission_number, full_name,
                            date_of_birth, gender, class_name,
                            study_arrangement, guardian_name,
                            guardian_phone, status, created_at
                        )
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING',
                                CURRENT_TIMESTAMP)
                        """,
                schoolId,
                admissionNumber,
                fullName,
                LocalDate.of(2010, 1, 1),
                "Male",
                "S1",
                "DAY",
                "Test Guardian",
                "+256700000003"
        );

        return jdbcTemplate.queryForObject(
                "SELECT id FROM students WHERE admission_number = ? AND school_id = ?",
                Long.class,
                admissionNumber,
                schoolId
        );
    }

    private String validStudentJson() {
        return """
                {
                    "fullName": "New Student From School A",
                    "dateOfBirth": "2010-05-12",
                    "gender": "Male",
                    "className": "S1",
                    "studyArrangement": "DAY",
                    "address": "Kampala",
                    "guardianName": "Test Parent",
                    "guardianPhone": "+256700000004",
                    "guardianEmail": "parent@example.com",
                    "emergencyContact": "+256700000005"
                }
                """;
    }
}
