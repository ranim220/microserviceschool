package edu.isgb.school.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

/**
 * Entité Course.
 *
 * Relation BIDIRECTIONNELLE Instructor <--> Course :
 *  • Course est le côté propriétaire (FK instructor_id dans la table course).
 *  • Instructor est le côté inverse (mappedBy = "instructor").
 *
 * Schéma :
 *   TABLE course : id, title, description, credits, instructor_id (FK)
 */
@Entity
@Table(name = "course")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;

    private int credits;

    // ─── Côté propriétaire de la relation Instructor <--> Course ──
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instructor_id")
    @JsonBackReference("instructor-courses")
    private Instructor instructor;

    // ─── Constructeurs ────────────────────────────────────────────
    public Course() {}

    public Course(String title, String description, int credits) {
        this.title = title;
        this.description = description;
        this.credits = credits;
    }

    // ─── Getters / Setters ────────────────────────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public Instructor getInstructor() { return instructor; }
    public void setInstructor(Instructor instructor) { this.instructor = instructor; }
}
