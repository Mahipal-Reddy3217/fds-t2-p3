package com.example.jobportal.controller;

import com.example.jobportal.config.CustomUserDetails;
import com.example.jobportal.model.Job;
import com.example.jobportal.service.JobService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping("/jobs")
    public String listJobs(@RequestParam(required = false) String keyword,
                           @RequestParam(required = false) String location,
                           @RequestParam(required = false) String skills,
                           Model model) {
        if (keyword != null || location != null || skills != null) {
            model.addAttribute("jobs", jobService.searchJobs(keyword != null ? keyword : "", location != null ? location : "", skills != null ? skills : ""));
        } else {
            model.addAttribute("jobs", jobService.findAll());
        }
        return "jobs";
    }

    @GetMapping("/job/{id}")
    public String jobDetails(@PathVariable Long id, Model model) {
        model.addAttribute("job", jobService.findById(id));
        return "job-details";
    }

    @GetMapping("/employer/job/post")
    public String showPostJobForm(Model model) {
        model.addAttribute("job", new Job());
        return "post-job";
    }

    @PostMapping("/employer/job/post")
    public String postJob(@Valid @ModelAttribute("job") Job job, BindingResult result, @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (result.hasErrors()) {
            return "post-job";
        }
        job.setEmployer(userDetails.getUser());
        jobService.save(job);
        return "redirect:/dashboard?success=Job posted successfully";
    }

    @PostMapping("/employer/job/delete/{id}")
    public String deleteJob(@PathVariable Long id) {
        jobService.delete(id);
        return "redirect:/dashboard?success=Job deleted successfully";
    }
}
