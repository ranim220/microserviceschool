package edu.isgb.school.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

/**
 * Entité Student.
 *
 * Relations :
 *  • UNIDIRECTIONNEL Student → Adresse  (@Embedded : colonnes dans la même table)
 *  • BIDIRECTIONNEL Student <--> School (@ManyToOne, côté propriétaire)
 *
 * Schéma :
 *   TABLE student : id, first_name, last_name, email, rue, ville,
 *                   code_postal, pays, school_id (FK → school.id)
 */
@Entity
@Table(name = "student")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(unique = true)
    private String email;

    // ─── UNIDIRECTIONNEL : Student → Adresse (@Embedded) ──────────
    @Embedded
    private Adresse adresse;

    // ─── BIDIRECTIONNEL Student <--> School (côté propriétaire) ───
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id")
    @JsonBackReference("school-students")
    private School school;

    // ─── Constructeurs ────────────────────────────────────────────
    public Student() {}

    public Student(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public Student(String firstName, String lastName, String email, Adresse adresse) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.adresse = adresse;
    }

    // ─── Getters / Setters ────────────────────────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Adresse getAdresse() { return adresse; }
    public void setAdresse(Adresse adresse) { this.adresse = adresse; }

    public School getSchool() { return school; }
    public void setSchool(School school) { this.school = school; }
}
