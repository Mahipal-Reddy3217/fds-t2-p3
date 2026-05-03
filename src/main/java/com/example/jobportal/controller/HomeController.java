package com.example.jobportal.controller;

import com.example.jobportal.config.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final com.example.jobportal.service.JobService jobService;
    private final com.example.jobportal.service.ApplicationService applicationService;

    public HomeController(com.example.jobportal.service.JobService jobService, com.example.jobportal.service.ApplicationService applicationService) {
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    @GetMapping("/")
    public String index(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails != null) {
            return "redirect:/dashboard";
        }
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        if (userDetails != null) {
            model.addAttribute("user", userDetails.getUser());
            String role = userDetails.getUser().getRole().name();
            if ("STUDENT".equals(role)) {
                model.addAttribute("myApplications", applicationService.findByApplicantId(userDetails.getUser().getId()));
                return "student-dashboard";
            } else if ("EMPLOYER".equals(role)) {
                model.addAttribute("myJobs", jobService.findByEmployerId(userDetails.getUser().getId()));
                return "employer-dashboard";
            } else if ("ADMIN".equals(role)) {
                model.addAttribute("allJobs", jobService.findAll());
                return "admin-dashboard";
            }
        }
        return "redirect:/login";
    }
}
