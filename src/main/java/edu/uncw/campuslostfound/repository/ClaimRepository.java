
package edu.uncw.campuslostfound.repository;

import edu.uncw.campuslostfound.model.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Handles database operations for ownership claims.
 *
 * Responsibilities:
 * - Save ownership claims
 * - Retrieve claims for security staff review
 * - Retrieve claims associated with a found item
 * - Save claim status changes
 */
@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {

    List<Claim> findByItemReportId(Long itemReportId);
}
