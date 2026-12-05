
package com.mazocompany.schoolsystem_v2.controller;

import com.mazocompany.schoolsystem_v2.dto.StudentRecords;
import com.mazocompany.schoolsystem_v2.entity.Student;
import com.mazocompany.schoolsystem_v2.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/school")
public class SchoolWebController {

    private static final int PAGE_SIZE = 20;

    private final StudentService studentService;

    public SchoolWebController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public String dashboard() {
        return "redirect:/school/students";
    }

    @GetMapping("/admissions/new")
    public String admissionForm(Model model) {
        model.addAttribute("studentRecords", new StudentRecords());
        return "school/admission-form";
    }

    @PostMapping("/admissions")
    public String submitAdmission(
            @Valid @ModelAttribute("studentRecords")
            StudentRecords studentRecords,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "school/admission-form";
        }

        studentService.save(studentRecords);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Admission record saved successfully."
        );

        return "redirect:/school/students";
    }

    @GetMapping("/students")
    public String students(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        return renderStudentRegister(
                q, className, status, page, false, model
        );
    }

    @GetMapping("/students/table")
    public String studentTable(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestHeader(value = "HX-Request", required = false)
            String hxRequest,
            Model model) {

        return renderStudentRegister(
                q,
                className,
                status,
                page,
                "true".equalsIgnoreCase(hxRequest),
                model
        );
    }

    private String renderStudentRegister(
            String q,
            String className,
            String status,
            int pageNumber,
            boolean htmxRequest,
            Model model) {

        String query = q == null ? "" : q.trim();

        if (query.length() > 100) {
            query = query.substring(0, 100);
        }

        String selectedClass = normalizeClassName(className);
        String selectedStatus = normalizeStatus(status);

        int safePage = Math.max(pageNumber, 0);

        PageRequest pageable = PageRequest.of(
                safePage,
                PAGE_SIZE,
                Sort.by(
                        Sort.Order.asc("fullName"),
                        Sort.Order.asc("id")
                )
        );

        Page<Student> studentPage =
                studentService.searchForCurrentSchool(
                        query,
                        selectedClass,
                        selectedStatus,
                        pageable
                );

        model.addAttribute("students", studentPage.getContent());
        model.addAttribute("studentPage", studentPage);

        model.addAttribute(
                "totalCount",
                studentService.countForCurrentSchool()
        );

        model.addAttribute(
                "pendingCount",
                studentService.countByStatusForCurrentSchool("PENDING")
        );

        model.addAttribute(
                "acceptedCount",
                studentService.countByStatusForCurrentSchool("ACCEPTED")
        );

        model.addAttribute(
                "rejectedCount",
                studentService.countByStatusForCurrentSchool("REJECTED")
        );

        model.addAttribute("q", query);
        model.addAttribute("className", selectedClass);
        model.addAttribute("status", selectedStatus);

        if (htmxRequest) {
            return "school/fragments/student-table :: registerResults";
        }

        return "school/student-register";
    }

    private String normalizeClassName(String className) {
        if (className == null) {
            return "";
        }

        String value = className.trim().toUpperCase();

        return value.matches("S[1-6]") ? value : "";
    }

    private String normalizeStatus(String status) {
        if (status == null) {
            return "";
        }

        String value = status.trim().toUpperCase();

        return switch (value) {
            case "PENDING", "ACCEPTED", "REJECTED" -> value;
            default -> "";
        };
    }

    @GetMapping("/students/{id}")
    public String studentProfile(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
                "student",
                studentService.findStudentById(id)
        );

        return "school/student-profile";
    }

    @PostMapping("/students/{id}/status")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {

        studentService.updateStudentStatus(id, status);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Admission status updated."
        );

        return "redirect:/school/students/" + id;
    }
}
