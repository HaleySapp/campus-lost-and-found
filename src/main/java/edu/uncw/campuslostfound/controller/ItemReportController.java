package edu.uncw.campuslostfound.controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Handles requests related to lost and found item reports.
 *
 * Planned responsibilities:
 * - Receive lost item report submissions from the user interface
 * - Receive found item report submissions from the user interface
 * - Send report requests to ItemReportService
 * - Return submission results to the user interface
 *
 * Related critical features:
 * - Community user posts a lost item.
 * - Community user posts a found item.
 *
 * Prototype responsibilities:
 * - Lost item report: Tyler
 * - Found item report: Haley
 */

@RestController
@RequestMapping("/api/reports")
public class ItemReportController {

    private final edu.uncw.campuslostfound.service.ItemReportService service;

    public ItemReportController(
            edu.uncw.campuslostfound.service.ItemReportService service) {
        this.service = service;
    }

    @PostMapping("/lost")
    public org.springframework.http.ResponseEntity<String> submitLostItem(
            @RequestBody edu.uncw.campuslostfound.model.LostItemReport report,
            jakarta.servlet.http.HttpSession session) {

        String campusId =
                (String) session.getAttribute("loggedInCampusId");

        if (campusId == null) {
            return org.springframework.http.ResponseEntity
                    .status(org.springframework.http.HttpStatus.UNAUTHORIZED)
                    .body("Login required.");
        }

        try {
            report.setOwnerCampusId(campusId);

            service.submitLostItem(report);

            return org.springframework.http.ResponseEntity.ok(
                    "Lost item report submitted for security review."
            );

        } catch (IllegalArgumentException e) {

            return org.springframework.http.ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    @org.springframework.web.bind.annotation.PutMapping("/{id}")
    public org.springframework.http.ResponseEntity<?> updateReport(
            @org.springframework.web.bind.annotation.PathVariable Long id,
            @RequestBody edu.uncw.campuslostfound.model.LostItemReport updatedReport,
            jakarta.servlet.http.HttpSession session) {

        String campusId =
                (String) session.getAttribute("loggedInCampusId");

        if (campusId == null) {
            return org.springframework.http.ResponseEntity
                    .status(org.springframework.http.HttpStatus.UNAUTHORIZED)
                    .body("Login required.");
        }

        try {
            return org.springframework.http.ResponseEntity.ok(
                    service.updateReportForUser(
                            id,
                            campusId,
                            updatedReport
                    )
            );

        } catch (IllegalArgumentException e) {

            return org.springframework.http.ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/{id}")
    public org.springframework.http.ResponseEntity<String> deleteReport(
            @org.springframework.web.bind.annotation.PathVariable Long id,
            jakarta.servlet.http.HttpSession session) {

        String campusId =
                (String) session.getAttribute("loggedInCampusId");

        if (campusId == null) {
            return org.springframework.http.ResponseEntity
                    .status(org.springframework.http.HttpStatus.UNAUTHORIZED)
                    .body("Login required.");
        }

        try {
            service.deleteReportForUser(id, campusId);

            return org.springframework.http.ResponseEntity.ok(
                    "Report deleted successfully."
            );

        } catch (IllegalArgumentException e) {

            return org.springframework.http.ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    @GetMapping
    public org.springframework.http.ResponseEntity<?> getMySubmissions(
            jakarta.servlet.http.HttpSession session) {

        String campusId =
                (String) session.getAttribute("loggedInCampusId");

        if (campusId == null) {
            return org.springframework.http.ResponseEntity
                    .status(org.springframework.http.HttpStatus.UNAUTHORIZED)
                    .body("Login required.");
        }

        return org.springframework.http.ResponseEntity.ok(
                service.getReportsForUser(campusId)
        );
    }
}