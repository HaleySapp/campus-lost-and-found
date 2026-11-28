package edu.uncw.campuslostfound.model;

import jakarta.persistence.Entity;

/**
 * Represents a found item report submitted to the system.
 *
 * Found item reports inherit the common fields from ItemReport.
 * A photo is required when submitting a found item.
 *
 * Related critical feature:
 * Community user posts a found item.
 *
 * Prototype responsibility: Haley
 */
@Entity
public class FoundItemReport extends ItemReport {

    public FoundItemReport() {
        super();
    }
}