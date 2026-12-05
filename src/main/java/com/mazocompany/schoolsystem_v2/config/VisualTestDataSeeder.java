
package com.mazocompany.schoolsystem_v2.config;

import com.mazocompany.schoolsystem_v2.entity.School;
import com.mazocompany.schoolsystem_v2.entity.SchoolUser;
import com.mazocompany.schoolsystem_v2.entity.Student;
import com.mazocompany.schoolsystem_v2.enums.UserRole;
import com.mazocompany.schoolsystem_v2.enums.UserStatus;
import com.mazocompany.schoolsystem_v2.repository.SchoolRepository;
import com.mazocompany.schoolsystem_v2.repository.SchoolUserRepository;
import com.mazocompany.schoolsystem_v2.repository.StudentRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Year;

@Component
@Profile("visual-test")
@ConditionalOnProperty(
        prefix = "app.visual-test",
        name = "seed-enabled",
        havingValue = "true"
)
public class VisualTestDataSeeder implements ApplicationRunner {

    private static final String SCHOOL_NAME =
            "Mazo Visual Testing Secondary School";

    private static final String SCHOOL_EMAIL =
            "visual-school@schoolsystem.test";

    private static final String SCHOOL_PHONE =
            "+256700000001";

    private static final String SECOND_SCHOOL_NAME =
            "Mazo Visual Testing Secondary School B";

    private static final String SECOND_SCHOOL_EMAIL =
            "visual-school-b@schoolsystem.test";

    private static final String SECOND_ADMIN_EMAIL =
            "visual.admin.b@schoolsystem.test";

    private final SchoolRepository schoolRepository;
    private final SchoolUserRepository schoolUserRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    private final String expectedDatabase;
    private final String adminEmail;
    private final String adminPassword;

    public VisualTestDataSeeder(
            SchoolRepository schoolRepository,
            SchoolUserRepository schoolUserRepository,
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate,
            @Value("${app.visual-test.expected-database}")
            String expectedDatabase,
            @Value("${app.visual-test.admin-email}")
            String adminEmail,
            @Value("${app.visual-test.admin-password}")
            String adminPassword
    ) {
        this.schoolRepository = schoolRepository;
        this.schoolUserRepository = schoolUserRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
        this.expectedDatabase = expectedDatabase;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        verifyDatabase();

        if (adminPassword == null || adminPassword.length() < 12) {
            throw new IllegalStateException(
                    "Set VISUAL_TEST_ADMIN_PASSWORD to a password " +
                            "of at least 12 characters in .env.test."
            );
        }

        School school = schoolRepository
                .findByContactEmailIgnoreCase(SCHOOL_EMAIL)
                .orElseGet(() -> schoolRepository.saveAndFlush(
                        new School(
                                SCHOOL_NAME,
                                SCHOOL_EMAIL,
                                SCHOOL_PHONE,
                                "Kampala, Uganda"
                        )
                ));

        ensureAdministrator(school);
        seedStudents(school);

        // A second isolated tenant is provided for manual tenant-boundary checks.
        School secondSchool = schoolRepository
                .findByContactEmailIgnoreCase(SECOND_SCHOOL_EMAIL)
                .orElseGet(() -> schoolRepository.saveAndFlush(
                        new School(
                                SECOND_SCHOOL_NAME,
                                SECOND_SCHOOL_EMAIL,
                                "+256700000002",
                                "Wakiso, Uganda"
                        )
                ));

        ensureAdministrator(secondSchool, SECOND_ADMIN_EMAIL,
                "Visual Test Administrator B", "+256700000002");
        seedSecondSchoolStudent(secondSchool);

        System.out.println(
                "Visual-test data is ready. Database: " +
                        expectedDatabase
        );
    }

    private void verifyDatabase() {

        String actualDatabase = jdbcTemplate.queryForObject(
                "SELECT current_database()",
                String.class
        );

        if (!expectedDatabase.equals(actualDatabase)) {
            throw new IllegalStateException(
                    "VISUAL TEST SEEDING ABORTED. Expected database '" +
                            expectedDatabase +
                            "' but connected to '" +
                            actualDatabase +
                            "'. No sample data was inserted."
            );
        }
    }

    private void ensureAdministrator(School school) {
        ensureAdministrator(
                school,
                adminEmail,
                "Visual Test Administrator",
                SCHOOL_PHONE
        );
    }

    private void ensureAdministrator(
            School school,
            String email,
            String fullName,
            String phone
    ) {

        var existingUser = schoolUserRepository
                .findByEmailIgnoreCase(email);

        if (existingUser.isPresent()) {

            SchoolUser user = existingUser.get();

            if (!user.getSchool().getId().equals(school.getId())
                    || user.getRole() != UserRole.SCHOOL_ADMIN
                    || user.getStatus() != UserStatus.ACTIVE) {

                throw new IllegalStateException(
                        "The configured visual-test administrator email " +
                                "already belongs to an incompatible account."
                );
            }

            return;
        }

        if (schoolUserRepository.existsBySchool_IdAndRole(
                school.getId(),
                UserRole.SCHOOL_ADMIN
        )) {
            throw new IllegalStateException(
                    "The visual-test school already has another " +
                            "administrator. Refusing to create a duplicate."
            );
        }

        SchoolUser admin = new SchoolUser(
                school,
                fullName,
                email,
                phone,
                passwordEncoder.encode(adminPassword),
                UserRole.SCHOOL_ADMIN
        );

        admin.activate();

        schoolUserRepository.save(admin);
    }

    private void seedSecondSchoolStudent(School school) {

        String admissionNumber = "VIS-B-0001";

        if (studentRepository.existsBySchool_IdAndAdmissionNumber(
                school.getId(),
                admissionNumber
        )) {
            return;
        }

        Student student = new Student();
        student.setSchool(school);
        student.setAdmissionNumber(admissionNumber);
        student.setFullName("Second School Sample Student");
        student.setDateOfBirth(LocalDate.of(2011, 6, 15));
        student.setGender("Male");
        student.setClassName("S2");
        student.setStudyArrangement("DAY");
        student.setAddress("Wakiso, Uganda");
        student.setGuardianName("Second School Guardian");
        student.setGuardianPhone("+256700000099");
        student.setGuardianEmail("guardian.b@example.test");
        student.setEmergencyContact("+256710000099");
        student.setStatus("PENDING");
        studentRepository.save(student);
    }

    private void seedStudents(School school) {

        String[] firstNames = {
                "Amina", "Daniel", "Sarah", "Michael", "Grace",
                "David", "Hannah", "Joseph", "Mary", "Isaac",
                "Esther", "Samuel", "Ruth", "Peter", "Joy",
                "Mariam", "John", "Rebecca", "Paul", "Faith",
                "Joshua", "Agnes", "Brian", "Lydia", "Moses"
        };

        String[] lastNames = {
                "Nakato", "Okello", "Nansubuga", "Kato", "Namara",
                "Ssemanda", "Akello", "Mugisha", "Achieng", "Ouma",
                "Nabirye", "Tumusiime", "Atim", "Ssekandi", "Nankya",
                "Kagoya", "Nabwire", "Byaruhanga", "Nambi", "Lukwago",
                "Nassali", "Mwesigwa", "Nakalema", "Bukenya", "Namutebi"
        };

        for (int i = 0; i < firstNames.length; i++) {

            String admissionNumber = String.format(
                    "VIS-TEST-%04d",
                    i + 1
            );

            if (studentRepository.existsBySchool_IdAndAdmissionNumber(
                    school.getId(),
                    admissionNumber
            )) {
                continue;
            }

            Student student = new Student();

            student.setSchool(school);
            student.setAdmissionNumber(admissionNumber);
            student.setFullName(
                    firstNames[i] + " " + lastNames[i]
            );

            student.setDateOfBirth(
                    LocalDate.of(
                            Year.now().getValue() - 12 - (i % 7),
                            (i % 12) + 1,
                            15
                    )
            );

            student.setGender(i % 2 == 0 ? "Female" : "Male");
            student.setClassName("S" + ((i % 6) + 1));

            student.setStudyArrangement(
                    i % 2 == 0 ? "DAY" : "BOARDING"
            );

            student.setAddress("Kampala, Uganda");

            student.setGuardianName(
                    "Guardian " + (i + 1)
            );

            student.setGuardianPhone(
                    String.format("+256700%06d", i + 1)
            );

            student.setGuardianEmail(
                    "guardian" + (i + 1) +
                            "@example.test"
            );

            student.setEmergencyContact(
                    String.format("+256710%06d", i + 1)
            );

            if (i % 5 == 0) {
                student.setStatus("ACCEPTED");
            } else if (i % 7 == 0) {
                student.setStatus("REJECTED");
            } else {
                student.setStatus("PENDING");
            }

            studentRepository.save(student);
        }
    }
}
