package com.mazocompany.schoolsystem_v2.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthPageController {

    @GetMapping("/")
    public String home() {
        return "redirect:/school/students";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
