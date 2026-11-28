
package edu.uncw.campuslostfound.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

/**
 * Represents an ownership claim submitted for a found item.
 *
 * Security staff review the supplied proof before
 * deciding whether the item can be returned.
 */
@Entity
public class Claim {

    public enum ClaimStatus {
        PENDING_REVIEW,
        APPROVED,
        REJECTED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "item_report_id", nullable = false)
    private FoundItemReport itemReport;

    private String claimantName;

    private String claimantContact;

    private String proofOfOwnership;

    private LocalDateTime submittedAt;

    @Enumerated(EnumType.STRING)
    private ClaimStatus status;

    public Claim() {
        this.submittedAt = LocalDateTime.now();
        this.status = ClaimStatus.PENDING_REVIEW;
    }

    public Long getId() {
        return id;
    }

    public FoundItemReport getItemReport() {
        return itemReport;
    }

    public void setItemReport(FoundItemReport itemReport) {
        this.itemReport = itemReport;
    }

    public String getClaimantName() {
        return claimantName;
    }

    public void setClaimantName(String claimantName) {
        this.claimantName = claimantName;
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

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public void setStatus(ClaimStatus status) {
        this.status = status;
    }
}
