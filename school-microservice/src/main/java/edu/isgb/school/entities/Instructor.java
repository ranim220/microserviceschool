package edu.isgb.school.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité Instructor.
 *
 * Relations :
 *  • BIDIRECTIONNEL Instructor <--> Course  (OneToMany, côté inverse)
 *  • BIDIRECTIONNEL Instructor <--> School  (ManyToMany, côté propriétaire)
 *
 * Schéma :
 *   TABLE instructor      : id, first_name, last_name, email, specialty
 *   TABLE course          : ... instructor_id (FK → instructor.id)
 *   TABLE instructor_school (table de jointure ManyToMany)
 */
@Entity
@Table(name = "instructor")
public class Instructor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(unique = true)
    private String email;

    private String specialty;

    // ─── BIDIRECTIONNEL Instructor <--> Course (côté inverse) ─────
    @OneToMany(mappedBy = "instructor",
               cascade = CascadeType.ALL,
               fetch = FetchType.LAZY,
               orphanRemoval = true)
    @JsonManagedReference("instructor-courses")
    private List<Course> courses = new ArrayList<>();

    // ─── BIDIRECTIONNEL Instructor <--> School (ManyToMany, propriétaire) ──
    @ManyToMany(fetch = FetchType.LAZY,
                cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinTable(
        name = "instructor_school",
        joinColumns = @JoinColumn(name = "instructor_id"),
        inverseJoinColumns = @JoinColumn(name = "school_id")
    )
    @JsonBackReference("school-instructors")
    private List<School> schools = new ArrayList<>();

    // ─── Constructeurs ────────────────────────────────────────────
    public Instructor() {}

    public Instructor(String firstName, String lastName, String email, String specialty) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.specialty = specialty;
    }

    // ─── Helper : ajout cours (maintien cohérence bidirectionnelle) ─
    public void addCourse(Course course) {
        courses.add(course);
        course.setInstructor(this);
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

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public List<Course> getCourses() { return courses; }
    public void setCourses(List<Course> courses) { this.courses = courses; }

    public List<School> getSchools() { return schools; }
    public void setSchools(List<School> schools) { this.schools = schools; }
}
