
package edu.uncw.campuslostfound.service;

import edu.uncw.campuslostfound.model.Claim;
import edu.uncw.campuslostfound.model.FoundItemReport;
import edu.uncw.campuslostfound.model.ItemReport;
import edu.uncw.campuslostfound.repository.ClaimRepository;
import edu.uncw.campuslostfound.repository.ItemReportRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles business logic for ownership claims.
 *
 * Responsibilities:
 * - Validate claim information
 * - Verify the claimed report is an approved found item
 * - Associate claims with the authenticated user
 * - Save claims for security staff review
 */
@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ItemReportRepository itemReportRepository;

    public ClaimService(
            ClaimRepository claimRepository,
            ItemReportRepository itemReportRepository) {

        this.claimRepository = claimRepository;
        this.itemReportRepository = itemReportRepository;
    }

    @Transactional
    public Claim submitClaim(
            Long itemReportId,
            String claimantContact,
            String proofOfOwnership,
            String authenticatedUsername) {

        if (authenticatedUsername == null ||
                authenticatedUsername.isBlank()) {
            throw new SecurityException(
                    "You must be logged in to submit a claim."
            );
        }

        if (itemReportId == null) {
            throw new IllegalArgumentException(
                    "A found item must be selected."
            );
        }

        if (claimantContact == null ||
                claimantContact.isBlank()) {
            throw new IllegalArgumentException(
                    "Contact information is required."
            );
        }

        if (proofOfOwnership == null ||
                proofOfOwnership.isBlank()) {
            throw new IllegalArgumentException(
                    "Proof of ownership is required."
            );
        }

        claimantContact = claimantContact.trim();
        proofOfOwnership = proofOfOwnership.trim();

        if (claimantContact.length() > 255) {
            throw new IllegalArgumentException(
                    "Contact information is too long."
            );
        }

        if (proofOfOwnership.length() < 10) {
            throw new IllegalArgumentException(
                    "Please provide more detailed proof of ownership."
            );
        }

        if (proofOfOwnership.length() > 255) {
            throw new IllegalArgumentException(
                    "Proof of ownership must be 255 characters or fewer."
            );
        }

        ItemReport report = itemReportRepository
                .findById(itemReportId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "The selected item was not found."
                        )
                );

        if (!(report instanceof FoundItemReport)) {
            throw new IllegalArgumentException(
                    "Claims can only be submitted for found items."
            );
        }

        if (report.getStatus() == null ||
                !report.getStatus().name().equals("APPROVED")) {
            throw new IllegalArgumentException(
                    "This item is not approved for public claims."
            );
        }

        Claim claim = new Claim();

        claim.setItemReport((FoundItemReport) report);
        claim.setClaimantName(authenticatedUsername.trim());
        claim.setClaimantContact(claimantContact);
        claim.setProofOfOwnership(proofOfOwnership);

        return claimRepository.save(claim);
    }
}
