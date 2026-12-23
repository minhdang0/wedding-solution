package com.invitation.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {
    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/admin")
    public String home(java.security.Principal principal, org.springframework.ui.Model model) {
        model.addAttribute("email", principal.getName());
        return "admin";
    }
}
