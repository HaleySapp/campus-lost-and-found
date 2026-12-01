package edu.uncw.campuslostfound.controller;

import edu.uncw.campuslostfound.model.ItemReport;
import edu.uncw.campuslostfound.model.ReportStatus;
import edu.uncw.campuslostfound.repository.ItemReportRepository;
import edu.uncw.campuslostfound.model.ReportPriority;


import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/staff")
public class StaffReviewController {

    private final ItemReportRepository repository;

    public StaffReviewController(ItemReportRepository repository) {
        this.repository = repository;
    }

    // Check if the user has staff permissions
    private boolean hasStaffAccess(HttpSession session) {

        String role = (String) session.getAttribute("loggedInRole");

        return session.getAttribute("loggedInCampusId") != null &&
                ("SECURITY_STAFF".equals(role) ||
                 "CAMPUS_ADMINISTRATOR".equals(role));
    }

    // Security Staff and Administrators can approve pending reports
    @PostMapping("/reports/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveReport(
            @PathVariable Long id,
            HttpSession session) {

        // Check if anyone is logged in
        if (session.getAttribute("loggedInCampusId") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Login required"));
        }

        // Check the user's permissions
        if (!hasStaffAccess(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Authorized staff only"));
        }

        // Find the report in MySQL
        Optional<ItemReport> result = repository.findById(id);

        if (result.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Report not found"));
        }

        ItemReport report = result.get();

        // Only approve reports waiting for review
        if (report.getStatus() != ReportStatus.PENDING_REVIEW) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Report is not pending review"));
        }

        // Change status and save it
        report.setStatus(ReportStatus.APPROVED);
        repository.save(report);

        return ResponseEntity.ok(
                Map.of("message", "Report approved successfully")
        );
    }

    // Get reports waiting for staff approval
    @GetMapping("/reports/pending")
    public ResponseEntity<?> getPendingReports(HttpSession session) {

        // Check if the user is logged in
        if (session.getAttribute("loggedInCampusId") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Login required"));
        }

        // Check the user's permissions
        if (!hasStaffAccess(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Authorized staff only"));
        }

        // Get all reports from MySQL
        List<ItemReport> reports = repository.findAll();

        // Keep only reports waiting for approval
        List<ItemReport> pendingReports = new ArrayList<>();

        for (ItemReport report : reports) {
            if (report.getStatus() == ReportStatus.PENDING_REVIEW) {
                pendingReports.add(report);
            }
        }

        return ResponseEntity.ok(pendingReports);
    }

    // Get all reports for Security Staff and Administrators
    @GetMapping("/reports/all")
    public ResponseEntity<?> getAllReports(HttpSession session) {

        // Check if the user is logged in
        if (session.getAttribute("loggedInCampusId") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Login required"));
        }

        // Check the user's permissions
        if (!hasStaffAccess(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Authorized staff only"));
        }

        // Return all reports from MySQL
        return ResponseEntity.ok(repository.findAll());
    }

    // Mark an item as returned to its owner
    @PutMapping("/reports/{id}/return")
    public ResponseEntity<Map<String, Object>> returnReport(
            @PathVariable Long id,
            HttpSession session) {

        // Check if the user is logged in
        if (session.getAttribute("loggedInCampusId") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Login required"));
        }

        // Check the user's permissions
        if (!hasStaffAccess(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Authorized staff only"));
        }

        // Find the report in MySQL
        Optional<ItemReport> result = repository.findById(id);

        if (result.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Report not found"));
        }

        ItemReport report = result.get();

        // Only approved or claimed items can be returned
        if (report.getStatus() != ReportStatus.APPROVED &&
            report.getStatus() != ReportStatus.CLAIMED) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Report cannot be returned"));
        }

        // Change the report status to returned
        report.setStatus(ReportStatus.RETURNED);

        // Save the changes to MySQL
        repository.save(report);

        return ResponseEntity.ok(
                Map.of("message", "Item marked as returned successfully")
        );
    }

// Samuel: Allow Administrators to change report priority
@PutMapping("/reports/{id}/priority")
public ResponseEntity<Map<String, Object>> updatePriority(
        @PathVariable Long id,
        @RequestBody Map<String, String> request,
        HttpSession session) {

    // Check if the user is logged in
    if (session.getAttribute("loggedInCampusId") == null) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Login required"));
    }

    // Get the user's role
    String role = (String) session.getAttribute("loggedInRole");

    // Only Administrators can change priority
    if (!"CAMPUS_ADMINISTRATOR".equals(role)) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "Administrators only"));
    }

    // Find the report in MySQL
    Optional<ItemReport> result = repository.findById(id);

    if (result.isEmpty()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Report not found"));
    }

    ItemReport report = result.get();

    // Get the selected priority
    String priority = request.get("priority");

    // Make sure the priority is valid
    if (!"LOW".equals(priority) &&
        !"MEDIUM".equals(priority) &&
        !"HIGH".equals(priority)) {

        return ResponseEntity.badRequest()
                .body(Map.of("message", "Invalid priority"));
    }

    // Change the report priority
    report.setPriority(ReportPriority.valueOf(priority));

    // Save the report to MySQL
    repository.save(report);

    return ResponseEntity.ok(
            Map.of("message", "Report priority updated successfully")
    );
}
}