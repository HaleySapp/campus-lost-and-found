
package edu.uncw.campuslostfound.controller;

import edu.uncw.campuslostfound.model.FoundItemReport;
import edu.uncw.campuslostfound.model.ItemReport;
import edu.uncw.campuslostfound.model.LostItemReport;
import edu.uncw.campuslostfound.service.ItemReportService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Handles requests related to lost and found item reports.
 *
 * Responsibilities:
 * - Receive lost-item submissions
 * - Receive found-item submissions
 * - Send report requests to ItemReportService
 * - Return submission results to the frontend
 *
 * Prototype responsibilities:
 * - Lost item reports: Tyler
 * - Found item reports: Haley
 */
@RestController
@RequestMapping("/api/reports")
public class ItemReportController {

    private final ItemReportService service;

    public ItemReportController(ItemReportService service) {
        this.service = service;
    }

    // Tyler's existing lost-item submission endpoint
    @PostMapping("/lost")
    public ResponseEntity<String> submitLostItem(
            @RequestBody LostItemReport report) {

        try {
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

    // Haley's found-item submission endpoint
    @PostMapping("/found")
    public ResponseEntity<String> submitFoundItem(
            @RequestBody FoundItemReport report) {

        try {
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

    // Existing report retrieval endpoint
    @GetMapping
    public List<ItemReport> getMySubmissions() {
        return service.getAllReports();
    }
}
