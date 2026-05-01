package edu.isgb.school.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

/**
 * Entité Department.
 *
 * Relation BIDIRECTIONNELLE School <--> Department :
 *  • Department est le côté propriétaire (FK school_id dans la table department).
 *  • School est le côté inverse (mappedBy = "school").
 *
 * Schéma retenu (Cas 2 – bidirectionnel avec FK) :
 *   TABLE department : id, name, school_id (FK → school.id)
 */
@Entity
@Table(name = "department")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    // ─── Côté propriétaire : porte la FK ──────────────────────────
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id")
    @JsonBackReference("school-departments")
    private School school;

    // ─── Constructeurs ────────────────────────────────────────────
    public Department() {}

    public Department(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // ─── Getters / Setters ────────────────────────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public School getSchool() { return school; }
    public void setSchool(School school) { this.school = school; }
}
