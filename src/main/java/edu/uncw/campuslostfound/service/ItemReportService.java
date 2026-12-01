package edu.uncw.campuslostfound.service;

import org.springframework.stereotype.Service;
import edu.uncw.campuslostfound.model.ReportPriority;

/**
 * Contains the business logic for lost and found item reports.
 *
 * Prototype responsibilities:
 * - Lost item report: Tyler
 * - Found item report: Haley
 * - Staff report management and priority: Samuel
 */
@Service
public class ItemReportService {

    private final edu.uncw.campuslostfound.repository.ItemReportRepository repository;

    public ItemReportService(
            edu.uncw.campuslostfound.repository.ItemReportRepository repository) {
        this.repository = repository;
    }

    public void submitLostItem(
            edu.uncw.campuslostfound.model.LostItemReport report) {

        if (report == null) {
            throw new IllegalArgumentException("Lost item report is required.");
        }

        java.util.List<String> invalidFields = new java.util.ArrayList<>();

        validateRequiredField(report.getItemName(), "Item Name", invalidFields);
        validateRequiredField(report.getCategory(), "Category", invalidFields);
        validateRequiredField(report.getDate(), "Date Lost", invalidFields);
        validateRequiredField(report.getLocation(), "Location", invalidFields);
        validateRequiredField(report.getColor(), "Color", invalidFields);
        validateRequiredField(report.getBrand(), "Brand", invalidFields);
        validateRequiredField(report.getDescription(), "Description", invalidFields);

        validateSafeField(report.getContactInfo(), "Contact Information", invalidFields);
        validateSafeField(report.getPhotoPath(), "Photo", invalidFields);

        if (!invalidFields.isEmpty()) {
            throw new IllegalArgumentException(
                    "Submission failed. Please review: "
                            + String.join(", ", invalidFields));
        }

        report.setItemName(report.getItemName().trim());
        report.setCategory(report.getCategory().trim());
        report.setDate(report.getDate().trim());
        report.setLocation(report.getLocation().trim());
        report.setColor(report.getColor().trim());
        report.setBrand(report.getBrand().trim());
        report.setDescription(report.getDescription().trim());

        if (report.getContactInfo() != null) {
            report.setContactInfo(report.getContactInfo().trim());
        }

        if (report.getPhotoPath() != null) {
            report.setPhotoPath(report.getPhotoPath().trim());
        }

        // Samuel: All new reports start with low priority
        report.setPriority(ReportPriority.LOW);

        // Make sure new reports require staff approval
        report.setStatus(
                edu.uncw.campuslostfound.model.ReportStatus.PENDING_REVIEW
        );

        repository.save(report);
    }

    public void submitFoundItem(
            edu.uncw.campuslostfound.model.FoundItemReport report) {

        if (report == null) {
            throw new IllegalArgumentException("Found item report is required.");
        }

        java.util.List<String> invalidFields = new java.util.ArrayList<>();

        validateRequiredField(report.getItemName(), "Item Name", invalidFields);
        validateRequiredField(report.getCategory(), "Category", invalidFields);
        validateRequiredField(report.getDate(), "Date Found", invalidFields);
        validateRequiredField(report.getLocation(), "Location", invalidFields);
        validateRequiredField(report.getColor(), "Color", invalidFields);
        validateRequiredField(report.getBrand(), "Brand", invalidFields);
        validateRequiredField(report.getDescription(), "Description", invalidFields);
        validateRequiredField(report.getPhotoPath(), "Photo", invalidFields);

        validateSafeField(report.getContactInfo(), "Contact Information", invalidFields);

        if (!invalidFields.isEmpty()) {
            throw new IllegalArgumentException(
                    "Submission failed. Please review: "
                            + String.join(", ", invalidFields));
        }

        report.setItemName(report.getItemName().trim());
        report.setCategory(report.getCategory().trim());
        report.setDate(report.getDate().trim());
        report.setLocation(report.getLocation().trim());
        report.setColor(report.getColor().trim());
        report.setBrand(report.getBrand().trim());
        report.setDescription(report.getDescription().trim());
        report.setPhotoPath(report.getPhotoPath().trim());

        if (report.getContactInfo() != null) {
            report.setContactInfo(report.getContactInfo().trim());
        }

        // Samuel: All new reports start with low priority
        report.setPriority(ReportPriority.LOW);

        // Make sure new reports require staff approval
        report.setStatus(
                edu.uncw.campuslostfound.model.ReportStatus.PENDING_REVIEW
        );

        repository.save(report);
    }

    public edu.uncw.campuslostfound.model.ItemReport updateReportForUser(
            Long reportId,
            String campusId,
            edu.uncw.campuslostfound.model.LostItemReport updatedReport) {

        edu.uncw.campuslostfound.model.ItemReport existing =
                repository.findById(reportId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Report not found."));

        if (!campusId.equals(existing.getOwnerCampusId())) {
            throw new IllegalArgumentException(
                    "You do not have permission to edit this report.");
        }

        if (existing.getStatus()
                != edu.uncw.campuslostfound.model.ReportStatus.PENDING_REVIEW) {

            throw new IllegalArgumentException(
                    "Only reports pending review can be edited.");
        }

        java.util.List<String> invalidFields = new java.util.ArrayList<>();

        validateRequiredField(updatedReport.getItemName(), "Item Name", invalidFields);
        validateRequiredField(updatedReport.getCategory(), "Category", invalidFields);
        validateRequiredField(updatedReport.getDate(), "Date Lost", invalidFields);
        validateRequiredField(updatedReport.getLocation(), "Location", invalidFields);
        validateRequiredField(updatedReport.getColor(), "Color", invalidFields);
        validateRequiredField(updatedReport.getBrand(), "Brand", invalidFields);
        validateRequiredField(updatedReport.getDescription(), "Description", invalidFields);

        validateSafeField(
                updatedReport.getContactInfo(),
                "Contact Information",
                invalidFields
        );

        validateSafeField(
                updatedReport.getPhotoPath(),
                "Photo",
                invalidFields
        );

        if (!invalidFields.isEmpty()) {
            throw new IllegalArgumentException(
                    "Update failed. Please review: "
                            + String.join(", ", invalidFields));
        }

        existing.setItemName(updatedReport.getItemName().trim());
        existing.setCategory(updatedReport.getCategory().trim());
        existing.setDate(updatedReport.getDate().trim());
        existing.setLocation(updatedReport.getLocation().trim());
        existing.setColor(updatedReport.getColor().trim());
        existing.setBrand(updatedReport.getBrand().trim());
        existing.setDescription(updatedReport.getDescription().trim());

        if (updatedReport.getContactInfo() != null) {
            existing.setContactInfo(
                    updatedReport.getContactInfo().trim()
            );
        }

        if (updatedReport.getPhotoPath() != null) {
            existing.setPhotoPath(
                    updatedReport.getPhotoPath().trim()
            );
        }

        return repository.save(existing);
    }

    public java.util.List<edu.uncw.campuslostfound.model.ItemReport> getReportsForUser(
            String campusId) {

        return repository.findByOwnerCampusId(campusId);
    }

    public java.util.List<java.util.Map<String, Object>> getApprovedPublicReports() {

        java.util.List<edu.uncw.campuslostfound.model.ItemReport> approvedReports =
                repository.findByStatus(
                        edu.uncw.campuslostfound.model.ReportStatus.APPROVED
                );

        // Samuel: Sort reports from highest to lowest priority
        approvedReports.sort((a, b) ->
                b.getPriority().compareTo(a.getPriority()));

        java.util.List<java.util.Map<String, Object>> publicReports =
                new java.util.ArrayList<>();

        for (edu.uncw.campuslostfound.model.ItemReport report : approvedReports) {

            java.util.Map<String, Object> publicReport =
                    new java.util.LinkedHashMap<>();

            publicReport.put("id", report.getId());

            publicReport.put(
                    "reportType",
                    report instanceof edu.uncw.campuslostfound.model.FoundItemReport
                            ? "FOUND"
                            : "LOST"
            );

            publicReport.put("itemName", report.getItemName());
            publicReport.put("category", report.getCategory());
            publicReport.put("date", report.getDate());
            publicReport.put("location", report.getLocation());
            publicReport.put("color", report.getColor());
            publicReport.put("brand", report.getBrand());
            publicReport.put("description", report.getDescription());
            publicReport.put("status", report.getStatus());

            // Samuel: Send the report priority to Community Posts
            publicReport.put("priority", report.getPriority());

            publicReports.add(publicReport);
        }

        return publicReports;
    }

    public void deleteReportForUser(
            Long reportId,
            String campusId) {

        edu.uncw.campuslostfound.model.ItemReport existing =
                repository.findById(reportId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Report not found."));

        if (!campusId.equals(existing.getOwnerCampusId())) {
            throw new IllegalArgumentException(
                    "You do not have permission to delete this report.");
        }

        if (existing.getStatus()
                != edu.uncw.campuslostfound.model.ReportStatus.PENDING_REVIEW) {

            throw new IllegalArgumentException(
                    "Only reports pending review can be deleted.");
        }

        repository.delete(existing);
    }

    // Samuel: Allow authorized staff to edit any report
    public void updateReportForStaff(
            Long reportId,
            edu.uncw.campuslostfound.model.LostItemReport updatedReport) {

        // Find the existing report
        edu.uncw.campuslostfound.model.ItemReport existing =
                repository.findById(reportId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Report not found."));

        // Check that the updated information is valid
        java.util.List<String> invalidFields =
                new java.util.ArrayList<>();

        validateRequiredField(updatedReport.getItemName(), "Item Name", invalidFields);
        validateRequiredField(updatedReport.getCategory(), "Category", invalidFields);
        validateRequiredField(updatedReport.getDate(), "Date", invalidFields);
        validateRequiredField(updatedReport.getLocation(), "Location", invalidFields);
        validateRequiredField(updatedReport.getColor(), "Color", invalidFields);
        validateRequiredField(updatedReport.getBrand(), "Brand", invalidFields);
        validateRequiredField(updatedReport.getDescription(), "Description", invalidFields);

        if (!invalidFields.isEmpty()) {
            throw new IllegalArgumentException(
                    "Update failed. Please review: "
                            + String.join(", ", invalidFields));
        }

        // Update the report information
        existing.setItemName(updatedReport.getItemName().trim());
        existing.setCategory(updatedReport.getCategory().trim());
        existing.setDate(updatedReport.getDate().trim());
        existing.setLocation(updatedReport.getLocation().trim());
        existing.setColor(updatedReport.getColor().trim());
        existing.setBrand(updatedReport.getBrand().trim());
        existing.setDescription(updatedReport.getDescription().trim());

        // Save the updated report
        repository.save(existing);
    }

    // Samuel: Allow authorized staff to delete any report
    public void deleteReportForStaff(Long reportId) {

        edu.uncw.campuslostfound.model.ItemReport existing =
                repository.findById(reportId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Report not found."));

        repository.delete(existing);
    }

    private void validateRequiredField(
            String value,
            String fieldName,
            java.util.List<String> invalidFields) {

        if (isBlank(value)) {
            invalidFields.add(fieldName + " is required");
            return;
        }

        validateSafeField(value, fieldName, invalidFields);
    }

    private void validateSafeField(
            String value,
            String fieldName,
            java.util.List<String> invalidFields) {

        if (value == null || value.isBlank()) {
            return;
        }

        String lowerValue = value.toLowerCase();

        if (value.contains("<")
                || value.contains(">")
                || lowerValue.contains("javascript:")
                || lowerValue.contains("<script")) {

            invalidFields.add(fieldName + " contains unsafe input");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}