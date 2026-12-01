package edu.uncw.campuslostfound.controller;

import edu.uncw.campuslostfound.model.FoundItemReport;
import edu.uncw.campuslostfound.model.LostItemReport;
import edu.uncw.campuslostfound.service.ItemReportService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Map;

/**
 * Handles lost-item and found-item reports.
 *
 * Tyler:
 * - Lost-item submissions
 * - User-owned report editing and deletion
 * - Viewing the logged-in user's submissions
 *
 * Haley:
 * - Found-item submissions
 * - Approved public Community Posts
 *
 * Samuel:
 * - Staff report management permissions
 * - Staff report editing and deletion
 */
@RestController
@RequestMapping("/api/reports")
public class ItemReportController {

    private final ItemReportService service;

    public ItemReportController(ItemReportService service) {
        this.service = service;
    }

    // Samuel: Check if the user has permission to manage all reports
    private boolean canManageReports(HttpSession session) {

        String campusId =
                (String) session.getAttribute("loggedInCampusId");

        String role =
                (String) session.getAttribute("loggedInRole");

        return campusId != null &&
                ("SECURITY_STAFF".equals(role) ||
                 "CAMPUS_ADMINISTRATOR".equals(role));
    }

    // Tyler: Submit a lost-item report
    @PostMapping("/lost")
    public ResponseEntity<String> submitLostItem(
            @RequestBody LostItemReport report,
            HttpSession session) {

        String campusId =
                (String) session.getAttribute("loggedInCampusId");

        if (campusId == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Login required.");
        }

        try {
            report.setOwnerCampusId(campusId);
            service.submitLostItem(report);

            return ResponseEntity.ok(
                    "Lost item report submitted for security review."
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // Haley: Submit a found-item report
    @PostMapping("/found")
    public ResponseEntity<String> submitFoundItem(
            @RequestBody FoundItemReport report,
            HttpSession session) {

        String campusId =
                (String) session.getAttribute("loggedInCampusId");

        if (campusId == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Login required.");
        }

        try {
            report.setOwnerCampusId(campusId);
            service.submitFoundItem(report);

            return ResponseEntity.ok(
                    "Found item report submitted for security review."
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // Tyler: Edit a report owned by the logged-in user
    @PutMapping("/{id}")
    public ResponseEntity<?> updateReport(
            @PathVariable Long id,
            @RequestBody LostItemReport updatedReport,
            HttpSession session) {

        String campusId =
                (String) session.getAttribute("loggedInCampusId");

        if (campusId == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Login required.");
        }

        try {
            return ResponseEntity.ok(
                    service.updateReportForUser(
                            id,
                            campusId,
                            updatedReport
                    )
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // Tyler: Delete a report owned by the logged-in user
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteReport(
            @PathVariable Long id,
            HttpSession session) {

        String campusId =
                (String) session.getAttribute("loggedInCampusId");

        if (campusId == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Login required.");
        }

        try {
            service.deleteReportForUser(id, campusId);

            return ResponseEntity.ok(
                    "Report deleted successfully."
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // Samuel: Allow Security Staff and Administrators to delete reports
    @DeleteMapping("/staff/{id}")
    public ResponseEntity<String> deleteReportForStaff(
            @PathVariable Long id,
            HttpSession session) {

        // Check the user's permission
        if (!canManageReports(session)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("You do not have permission to delete reports.");
        }

        try {

            // Delete the selected report
            service.deleteReportForStaff(id);

            return ResponseEntity.ok(
                    "Report deleted successfully."
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (DataIntegrityViolationException e) {

            // Prevent deletion if related database records exist
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("This report cannot be deleted because it has related records.");
        }
    }

    // Samuel: Allow Security Staff and Administrators to edit reports
    @PutMapping("/staff/{id}")
    public ResponseEntity<String> updateReportForStaff(
            @PathVariable Long id,
            @RequestBody LostItemReport updatedReport,
            HttpSession session) {

        // Check the user's permission
        if (!canManageReports(session)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("You do not have permission to edit reports.");
        }

        try {

            // Update the selected report
            service.updateReportForStaff(id, updatedReport);

            return ResponseEntity.ok(
                    "Report updated successfully."
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // Haley: Retrieve only approved reports for Community Posts
    @GetMapping("/public")
    public ResponseEntity<List<Map<String, Object>>> getPublicReports() {

        return ResponseEntity.ok(
                service.getApprovedPublicReports()
        );
    }

    // Tyler: Retrieve only the logged-in user's submissions
    @GetMapping
    public ResponseEntity<?> getMySubmissions(
            HttpSession session) {

        String campusId =
                (String) session.getAttribute("loggedInCampusId");

        if (campusId == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Login required.");
        }

        return ResponseEntity.ok(
                service.getReportsForUser(campusId)
        );
    }
}