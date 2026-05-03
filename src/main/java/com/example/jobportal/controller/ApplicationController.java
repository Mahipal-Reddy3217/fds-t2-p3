package com.example.jobportal.controller;

import com.example.jobportal.config.CustomUserDetails;
import com.example.jobportal.model.Application;
import com.example.jobportal.model.Job;
import com.example.jobportal.service.ApplicationService;
import com.example.jobportal.service.JobService;
import com.example.jobportal.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
public class ApplicationController {

    private final ApplicationService applicationService;
    private final JobService jobService;
    private final UserService userService;

    @Value("${upload.dir}")
    private String uploadDir;

    public ApplicationController(ApplicationService applicationService, JobService jobService, UserService userService) {
        this.applicationService = applicationService;
        this.jobService = jobService;
        this.userService = userService;
    }

    @PostMapping("/student/apply/{jobId}")
    public String applyForJob(@PathVariable Long jobId,
                              @RequestParam("resume") MultipartFile resume,
                              @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (applicationService.hasApplied(userDetails.getUser().getId(), jobId)) {
            return "redirect:/job/" + jobId + "?error=Already applied";
        }

        Job job = jobService.findById(jobId);
        Application application = new Application();
        application.setJob(job);
        application.setApplicant(userDetails.getUser());

        if (!resume.isEmpty()) {
            try {
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                String filename = userDetails.getUser().getId() + "_" + resume.getOriginalFilename();
                Path filePath = uploadPath.resolve(filename);
                Files.copy(resume.getInputStream(), filePath);
                application.setResumePath(filename);
                
                // Update user profile resume as well
                userService.updateResume(userDetails.getUser(), filename);
            } catch (IOException e) {
                e.printStackTrace();
                return "redirect:/job/" + jobId + "?error=Resume upload failed";
            }
        } else if (userDetails.getUser().getResumePath() != null) {
            application.setResumePath(userDetails.getUser().getResumePath());
        }

        applicationService.save(application);
        return "redirect:/dashboard?success=Applied successfully";
    }

    @PostMapping("/student/resume/upload")
    public String uploadResumeFromDashboard(@RequestParam("resume") MultipartFile resume,
                                            @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (!resume.isEmpty()) {
            try {
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                String filename = userDetails.getUser().getId() + "_" + resume.getOriginalFilename();
                Path filePath = uploadPath.resolve(filename);
                Files.copy(resume.getInputStream(), filePath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                
                // Update user profile resume
                userService.updateResume(userDetails.getUser(), filename);
            } catch (IOException e) {
                e.printStackTrace();
                return "redirect:/dashboard?error=Resume upload failed";
            }
        }
        return "redirect:/dashboard?success=Resume updated successfully";
    }

    @PostMapping("/employer/application/{id}/status")
    public String updateApplicationStatus(@PathVariable Long id, @RequestParam("status") String status) {
        Application application = applicationService.findById(id);
        application.setStatus(status);
        applicationService.save(application);
        return "redirect:/employer/applications/" + application.getJob().getId();
    }
    
    @GetMapping("/employer/applications/{jobId}")
    public String viewApplications(@PathVariable Long jobId, Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        Job job = jobService.findById(jobId);
        if (!job.getEmployer().getId().equals(userDetails.getUser().getId())) {
            return "redirect:/dashboard?error=Unauthorized";
        }
        model.addAttribute("job", job);
        model.addAttribute("applications", applicationService.findByJobId(jobId));
        return "employer-applications";
    }
}
