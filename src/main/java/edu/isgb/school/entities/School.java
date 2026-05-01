package edu.isgb.school.entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité School.
 *
 * Relations :
 *  • BIDIRECTIONNEL School <--> Department  (OneToMany / ManyToOne)
 *  • BIDIRECTIONNEL School <--> Instructor  (ManyToMany)
 *  • BIDIRECTIONNEL School <--> Student     (OneToMany / ManyToOne)
 */
@Entity
@Table(name = "school")
public class School {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String address;

    // ─── School <--> Department (School est le côté "mappedBy") ──
    @OneToMany(mappedBy = "school",
               cascade = CascadeType.ALL,
               fetch = FetchType.LAZY,
               orphanRemoval = true)
    @JsonManagedReference("school-departments")
    private List<Department> departments = new ArrayList<>();

    // ─── School <--> Instructor (ManyToMany – propriétaire : Instructor) ──
    @ManyToMany(mappedBy = "schools",
                fetch = FetchType.LAZY)
    @JsonManagedReference("school-instructors")
    private List<Instructor> instructors = new ArrayList<>();

    // ─── School <--> Student (School est le côté "mappedBy") ──────
    @OneToMany(mappedBy = "school",
               cascade = CascadeType.ALL,
               fetch = FetchType.LAZY,
               orphanRemoval = true)
    @JsonManagedReference("school-students")
    private List<Student> students = new ArrayList<>();

    // ─── Constructeurs ────────────────────────────────────────────
    public School() {}

    public School(String name, String address) {
        this.name = name;
        this.address = address;
    }

    // ─── Helpers (maintien cohérence bidirectionnelle) ────────────
    public void addDepartment(Department dept) {
        departments.add(dept);
        dept.setSchool(this);
    }

    public void addStudent(Student student) {
        students.add(student);
        student.setSchool(this);
    }

    public void addInstructor(Instructor instructor) {
        instructors.add(instructor);
        instructor.getSchools().add(this);
    }

    // ─── Getters / Setters ────────────────────────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public List<Department> getDepartments() { return departments; }
    public void setDepartments(List<Department> departments) { this.departments = departments; }

    public List<Instructor> getInstructors() { return instructors; }
    public void setInstructors(List<Instructor> instructors) { this.instructors = instructors; }

    public List<Student> getStudents() { return students; }
    public void setStudents(List<Student> students) { this.students = students; }
}
