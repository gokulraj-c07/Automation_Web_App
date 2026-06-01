package com.functions.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import com.functions.project.models.*;
import com.functions.project.repository.ServiceLogRepository;
import com.functions.project.services.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.Map;

@Controller
public class MainController {

    @Autowired
    private OSService osService;

    @Autowired
    private ServiceLogRepository serviceLogRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @GetMapping("/")
    public String indexPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/auth/login";
        }
        model.addAttribute("username", user.getName());
        model.addAttribute("deviceName", osService.getDeviceName());

        // Dashboard Stats for "Application" card
        java.time.LocalDateTime monthStart = java.time.LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0)
                .withSecond(0).withNano(0);
        long serviceTotal = serviceLogRepository.countByActionContaining("Service");
        long serviceMonth = serviceLogRepository.countByActionContainingAndTimestampAfter("Service", monthStart);

        long diskSpaceTotal = serviceLogRepository.countByActionContaining("Disk Space");
        long diskSpaceMonth = serviceLogRepository.countByActionContainingAndTimestampAfter("Disk Space", monthStart);

        model.addAttribute("serviceTotal", serviceTotal);
        model.addAttribute("serviceMonth", serviceMonth);
        model.addAttribute("diskSpaceTotal", diskSpaceTotal);
        model.addAttribute("diskSpaceMonth", diskSpaceMonth);

        return "index";
    }

    @PostMapping("/api/os-service/execute")
    @ResponseBody
    public ResponseEntity<?> executeServiceAction(
            @RequestParam String serverName,
            @RequestParam String serviceName,
            @RequestParam String action,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(required = false) Long logId,
            HttpSession session) {

        try {
            // 1. Verify Server Name
            String actualDeviceName = osService.getDeviceName();
            if (!actualDeviceName.equalsIgnoreCase(serverName)) {
                return ResponseEntity.status(400).body("Invalid Server Name: " + serverName);
            }

            // 2. Authenticate user
            User loggedInUser = (User) session.getAttribute("loggedInUser");
            if (loggedInUser == null || !loggedInUser.getEmail().equalsIgnoreCase(email)) {
                return ResponseEntity.status(403).body("Unauthorized: You must use your own logged-in email ("
                        + (loggedInUser != null ? loggedInUser.getEmail() : "None") + ")");
            }

            if (!passwordEncoder.matches(password, loggedInUser.getPassword())) {
                return ResponseEntity.status(401).body("Invalid password");
            }

            // 3. Execute service action
            Map<String, String> result = osService.executeAction(serviceName, action);

            // 4. Update existing log or create new one with status
            String status = result.containsKey("error") ? "Failure" : "Success";
            if (logId != null) {
                serviceLogRepository.findById(logId).ifPresent(log -> {
                    log.setStatus(status);
                    serviceLogRepository.save(log);
                });
            } else {
                serviceLogRepository.save(new ServiceLog(loggedInUser.getEmail(), loggedInUser.getName(),
                        "Execute: " + action + " on " + serviceName, status));
            }

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/api/os-service/disk-space/execute")
    @ResponseBody
    public ResponseEntity<?> executeDiskSpaceAction(
            @RequestParam String serverName,
            @RequestParam String action,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(required = false) Long logId,
            HttpSession session) {

        try {
            // 1. Verify Server Name
            String actualDeviceName = osService.getDeviceName();
            if (!actualDeviceName.equalsIgnoreCase(serverName)) {
                return ResponseEntity.status(400).body("Invalid Server Name: " + serverName);
            }

            // 2. Authenticate user
            User loggedInUser = (User) session.getAttribute("loggedInUser");
            if (loggedInUser == null || !loggedInUser.getEmail().equalsIgnoreCase(email)) {
                return ResponseEntity.status(403).body("Unauthorized: You must use your own logged-in email ("
                        + (loggedInUser != null ? loggedInUser.getEmail() : "None") + ")");
            }

            if (!passwordEncoder.matches(password, loggedInUser.getPassword())) {
                return ResponseEntity.status(401).body("Invalid password");
            }

            // 3. Execute action
            Map<String, String> result;
            if ("Query".equalsIgnoreCase(action)) {
                result = osService.getDiskSpaceInfo();
            } /*
               * else if ("Cleanup".equalsIgnoreCase(action)) {
               * result = osService.cleanupDiskSpace();
               * }
               */ else {
                return ResponseEntity.badRequest().body("Invalid Action: " + action);
            }

            // 4. Update log
            String status = result.containsKey("error") ? "Failure" : "Success";
            if (logId != null) {
                serviceLogRepository.findById(logId).ifPresent(log -> {
                    log.setStatus(status);
                    serviceLogRepository.save(log);
                });
            } else {
                serviceLogRepository.save(new ServiceLog(loggedInUser.getEmail(), loggedInUser.getName(),
                        "Disk Space: " + action, status));
            }

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/api/reports/generate")
    @ResponseBody
    public ResponseEntity<?> generateReport(
            @RequestParam String category,
            @RequestParam String tasks,
            @RequestParam String reportType) {

        try {
            boolean hasTask = tasks != null && !tasks.isEmpty() && !tasks.equalsIgnoreCase("Select Task");

            if (reportType.equalsIgnoreCase("pdf")) { // "Number Of Time Executed"
                if (hasTask) {
                    return ResponseEntity.ok(serviceLogRepository.getExecutionCountsByTask(tasks));
                }
                return ResponseEntity.ok(serviceLogRepository.getExecutionCounts());
            } else if (reportType.equalsIgnoreCase("csv")) { // "User based"
                if (hasTask) {
                    return ResponseEntity.ok(serviceLogRepository.findByActionContaining(tasks));
                }
                return ResponseEntity.ok(serviceLogRepository.findAll());
            }
            return ResponseEntity.badRequest().body("Invalid report type");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/api/logs/service-card-click")
    @ResponseBody
    public ResponseEntity<?> logServiceCardClick(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            ServiceLog log = serviceLogRepository
                    .save(new ServiceLog(user.getEmail(), user.getName(), "Click Service Card", ""));
            return ResponseEntity.ok(log);
        }
        return ResponseEntity.status(401).body("Not logged in");
    }

    @PostMapping("/api/logs/disk-space-card-click")
    @ResponseBody
    public ResponseEntity<?> logDiskSpaceCardClick(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            ServiceLog log = serviceLogRepository
                    .save(new ServiceLog(user.getEmail(), user.getName(), "Click Disk Space Card", ""));
            return ResponseEntity.ok(log);
        }
        return ResponseEntity.status(401).body("Not logged in");
    }
}