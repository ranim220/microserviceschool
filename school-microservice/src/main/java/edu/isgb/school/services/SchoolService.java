package edu.isgb.school.services;

import edu.isgb.school.entities.*;
import edu.isgb.school.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service métier pour la gestion de l'école.
 *
 * Respecte l'architecture en couches :
 *  Controller  →  Service  →  Repository  →  Base de données
 *
 * Ce service contient UNIQUEMENT la logique métier.
 * L'accès aux données est délégué aux interfaces Repository (Spring Data JPA).
 */
@Service
@Transactional
public class SchoolService {

    // ─── Injection des repositories ───────────────────────────────
    private final SchoolRepository      schoolRepository;
    private final StudentRepository     studentRepository;
    private final InstructorRepository  instructorRepository;
    private final CourseRepository      courseRepository;

    @Autowired
    public SchoolService(SchoolRepository schoolRepository,
                         StudentRepository studentRepository,
                         InstructorRepository instructorRepository,
                         CourseRepository courseRepository) {
        this.schoolRepository     = schoolRepository;
        this.studentRepository    = studentRepository;
        this.instructorRepository = instructorRepository;
        this.courseRepository     = courseRepository;
    }

    // ─────────────────────────────────────────────────────────────
    // a. Créer une nouvelle School avec des Students, Instructors et Departments
    // ─────────────────────────────────────────────────────────────
    public School createSchool(School school) {
        // Les associations (departments, students) sont gérées via CascadeType.ALL
        // On s'assure de la cohérence bidirectionnelle
        if (school.getDepartments() != null) {
            school.getDepartments().forEach(dept -> dept.setSchool(school));
        }
        if (school.getStudents() != null) {
            school.getStudents().forEach(student -> student.setSchool(school));
        }
        if (school.getInstructors() != null) {
            school.getInstructors().forEach(instructor -> {
                if (!instructor.getSchools().contains(school)) {
                    instructor.getSchools().add(school);
                }
            });
        }
        return schoolRepository.save(school);
    }

    // ─────────────────────────────────────────────────────────────
    // b. Retourner une School par son id
    // ─────────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public School getSchoolById(Long id) {
        return schoolRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("School introuvable avec l'id : " + id));
    }

    // ─────────────────────────────────────────────────────────────
    // c. Créer un Student avec son Adresse et son School
    // ─────────────────────────────────────────────────────────────
    public Student createStudent(Student student, Long schoolId) {
        School school = getSchoolById(schoolId);
        student.setSchool(school);
        school.getStudents().add(student); // maintien cohérence bidirectionnelle
        return studentRepository.save(student);
    }

    // ─────────────────────────────────────────────────────────────
    // d. Lister tous les Students
    // ─────────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // ─────────────────────────────────────────────────────────────
    // e. Créer un Instructor avec une liste de cours
    // ─────────────────────────────────────────────────────────────
    public Instructor createInstructor(Instructor instructor) {
        // Maintien cohérence bidirectionnelle Instructor <--> Course
        if (instructor.getCourses() != null) {
            instructor.getCourses().forEach(course -> course.setInstructor(instructor));
        }
        return instructorRepository.save(instructor);
    }

    // ─────────────────────────────────────────────────────────────
    // f. Lister les Instructors par nom (lastName)
    // ─────────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<Instructor> getInstructorsByName(String lastName) {
        return instructorRepository.findByLastNameContainingIgnoreCase(lastName);
    }

    // ─────────────────────────────────────────────────────────────
    // g. Retourner un Instructor par son id
    // ─────────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public Instructor getInstructorById(Long id) {
        return instructorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Instructor introuvable avec l'id : " + id));
    }

    // ─────────────────────────────────────────────────────────────
    // h. Retourner un Course par son id
    // ─────────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course introuvable avec l'id : " + id));
    }

    // ─────────────────────────────────────────────────────────────
    // i. Lister les Courses d'un Instructor par son id
    // ─────────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<Course> getCoursesByInstructor(Long instructorId) {
        // Vérification que l'instructeur existe
        getInstructorById(instructorId);
        return courseRepository.findByInstructorId(instructorId);
    }

    // ─────────────────────────────────────────────────────────────
    // j. Ajouter un nouveau Course à un Instructor existant
    // ─────────────────────────────────────────────────────────────
    public Course addCourseToInstructor(Long instructorId, Course course) {
        Instructor instructor = getInstructorById(instructorId);
        instructor.addCourse(course);          // maintien cohérence bidirectionnelle
        instructorRepository.save(instructor); // cascade sauvegarde le course
        return course;
    }

    // ─────────────────────────────────────────────────────────────
    // Méthodes utilitaires supplémentaires
    // ─────────────────────────────────────────────────────────────

    /** Liste toutes les écoles */
    @Transactional(readOnly = true)
    public List<School> getAllSchools() {
        return schoolRepository.findAll();
    }

    /** Liste tous les instructeurs */
    @Transactional(readOnly = true)
    public List<Instructor> getAllInstructors() {
        return instructorRepository.findAll();
    }
}
