
package edu.uncw.campuslostfound.repository;

import edu.uncw.campuslostfound.model.ItemReport;
import edu.uncw.campuslostfound.model.ReportStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Handles database operations for lost and found item reports.
 *
 * Tyler:
 * - Store and retrieve user-owned reports
 * - Support editing and deletion
 *
 * Haley:
 * - Store found-item reports
 * - Retrieve approved reports for Community Posts
 */
@Repository
public interface ItemReportRepository
        extends JpaRepository<ItemReport, Long> {

    // Existing report retrieval
    default List<ItemReport> getAllReports() {
        return findAll();
    }

    // Tyler: Retrieve reports owned by the logged-in user
    List<ItemReport> findByOwnerCampusId(String ownerCampusId);

    // Haley: Retrieve only security-approved reports
    List<ItemReport> findByStatus(ReportStatus status);
}
