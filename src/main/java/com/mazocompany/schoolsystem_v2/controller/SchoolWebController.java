package com.mazocompany.schoolsystem_v2.controller;

import com.mazocompany.schoolsystem_v2.dto.StudentRecords;
import com.mazocompany.schoolsystem_v2.entity.Student;
import com.mazocompany.schoolsystem_v2.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/school")
public class SchoolWebController {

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
            Model model) {

        List<Student> all = studentService.returnAll();

        model.addAttribute("students", filter(all, q, className, status));
        model.addAttribute("totalCount", all.size());
        model.addAttribute("pendingCount", count(all, "PENDING"));
        model.addAttribute("acceptedCount", count(all, "ACCEPTED"));
        model.addAttribute("rejectedCount", count(all, "REJECTED"));

        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("className", className == null ? "" : className);
        model.addAttribute("status", status == null ? "" : status);

        return "school/student-register";
    }

    @GetMapping("/students/table")
    public String studentTable(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String status,
            @RequestHeader(value = "HX-Request", required = false) String hxRequest,
            Model model) {

        List<Student> all = studentService.returnAll();
        List<Student> filtered = filter(all, q, className, status);

        // HTMX receives only the table body. A normal browser request receives
        // the complete register page, so the form still works without JavaScript.
        if ("true".equalsIgnoreCase(hxRequest)) {
            model.addAttribute("students", filtered);
            return "school/fragments/student-table :: tableContent";
        }

        model.addAttribute("students", filtered);
        model.addAttribute("totalCount", all.size());
        model.addAttribute("pendingCount", count(all, "PENDING"));
        model.addAttribute("acceptedCount", count(all, "ACCEPTED"));
        model.addAttribute("rejectedCount", count(all, "REJECTED"));
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("className", className == null ? "" : className);
        model.addAttribute("status", status == null ? "" : status);

        return "school/student-register";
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

    private List<Student> filter(
            List<Student> students,
            String q,
            String className,
            String status) {

        String query = q == null
                ? ""
                : q.trim().toLowerCase(Locale.ROOT);

        return students.stream()
                .filter(s ->
                        query.isEmpty()
                                || safe(s.getFullName()).contains(query)
                                || safe(s.getAdmissionNumber()).contains(query)
                )
                .filter(s ->
                        className == null
                                || className.isBlank()
                                || className.equals(s.getClassName())
                )
                .filter(s ->
                        status == null
                                || status.isBlank()
                                || status.equalsIgnoreCase(s.getStatus())
                )
                .toList();
    }

    private long count(List<Student> students, String status) {
        return students.stream()
                .filter(s -> status.equalsIgnoreCase(s.getStatus()))
                .count();
    }

    private String safe(String value) {
        return value == null
                ? ""
                : value.toLowerCase(Locale.ROOT);
    }
}