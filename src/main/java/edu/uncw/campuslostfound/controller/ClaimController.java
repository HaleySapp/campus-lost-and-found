
package edu.uncw.campuslostfound.controller;

import edu.uncw.campuslostfound.model.Claim;
import edu.uncw.campuslostfound.service.ClaimService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Handles ownership claims for found items.
 *
 * Community users can submit proof of ownership.
 * Security staff must review claims before approving them.
 */
@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    /**
     * Request body for an ownership claim.
     *
     * The claimant's identity is obtained from the login
     * session, not from user-supplied JSON.
     */
    public static class ClaimRequest {

        private Long itemReportId;
        private String claimantContact;
        private String proofOfOwnership;

        public Long getItemReportId() {
            return itemReportId;
        }

        public void setItemReportId(Long itemReportId) {
            this.itemReportId = itemReportId;
        }

        public String getClaimantContact() {
            return claimantContact;
        }

        public void setClaimantContact(String claimantContact) {
            this.claimantContact = claimantContact;
        }

        public String getProofOfOwnership() {
            return proofOfOwnership;
        }

        public void setProofOfOwnership(String proofOfOwnership) {
            this.proofOfOwnership = proofOfOwnership;
        }
    }

    // Submit an ownership claim for security review
    @PostMapping
    public ResponseEntity<?> submitClaim(
            @RequestBody ClaimRequest request,
            HttpSession session) {

        String campusId =
                (String) session.getAttribute("loggedInCampusId");

        if (campusId == null || campusId.isBlank()) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Login required to submit a claim.");
        }

        try {
            Claim claim = claimService.submitClaim(
                    request.getItemReportId(),
                    request.getClaimantContact(),
                    request.getProofOfOwnership(),
                    campusId
            );

            // Return limited confirmation data,
            // not private claim information.
            return ResponseEntity.status(HttpStatus.CREATED).body(
                    java.util.Map.of(
                            "message", "Claim submitted for security review.",
                            "claimId", claim.getId(),
                            "status", claim.getStatus().name()
                    )
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (SecurityException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(e.getMessage());
        }
    }
}
