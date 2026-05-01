package edu.isgb.school.test;

import edu.isgb.school.entities.*;
import edu.isgb.school.services.SchoolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST de test pour tous les endpoints du SchoolService.
 * URL de base : http://localhost:8080/api
 *
 * Tester avec Postman ou Insomnia.
 */
@RestController
@RequestMapping("/api")
public class TestSchoolController {

    private final SchoolService schoolService;

    @Autowired
    public TestSchoolController(SchoolService schoolService) {
        this.schoolService = schoolService;
    }

    // ═══════════════════════════════════════════════════
    //  SCHOOL
    // ═══════════════════════════════════════════════════

    /**
     * a. Créer une School (avec departments, students, instructors dans le body)
     * POST http://localhost:8080/api/schools
     */
    @PostMapping("/schools")
    public ResponseEntity<School> createSchool(@RequestBody School school) {
        School saved = schoolService.createSchool(school);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * b. Récupérer une School par id
     * GET http://localhost:8080/api/schools/{id}
     */
    @GetMapping("/schools/{id}")
    public ResponseEntity<School> getSchoolById(@PathVariable Long id) {
        return ResponseEntity.ok(schoolService.getSchoolById(id));
    }

    /**
     * Lister toutes les Schools
     * GET http://localhost:8080/api/schools
     */
    @GetMapping("/schools")
    public ResponseEntity<List<School>> getAllSchools() {
        return ResponseEntity.ok(schoolService.getAllSchools());
    }

    // ═══════════════════════════════════════════════════
    //  STUDENT
    // ═══════════════════════════════════════════════════

    /**
     * c. Créer un Student avec son Adresse et son School
     * POST http://localhost:8080/api/schools/{schoolId}/students
     *
     * Body JSON :
     * {
     *   "firstName": "Ali",
     *   "lastName": "Ben Salah",
     *   "email": "ali@isgb.tn",
     *   "adresse": {
     *     "rue": "5 Rue de la République",
     *     "ville": "Bizerte",
     *     "codePostal": "7000",
     *     "pays": "Tunisie"
     *   }
     * }
     */
    @PostMapping("/schools/{schoolId}/students")
    public ResponseEntity<Student> createStudent(@PathVariable Long schoolId,
                                                 @RequestBody Student student) {
        Student saved = schoolService.createStudent(student, schoolId);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * d. Lister tous les Students
     * GET http://localhost:8080/api/students
     */
    @GetMapping("/students")
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(schoolService.getAllStudents());
    }

    // ═══════════════════════════════════════════════════
    //  INSTRUCTOR
    // ═══════════════════════════════════════════════════

    /**
     * e. Créer un Instructor avec une liste de cours
     * POST http://localhost:8080/api/instructors
     *
     * Body JSON :
     * {
     *   "firstName": "Wafa",
     *   "lastName": "Neji",
     *   "email": "wafa@isgb.tn",
     *   "specialty": "Java",
     *   "courses": [
     *     { "title": "Java Avancé", "description": "Spring Boot", "credits": 3 },
     *     { "title": "Architecture Logicielle", "description": "Microservices", "credits": 4 }
     *   ]
     * }
     */
    @PostMapping("/instructors")
    public ResponseEntity<Instructor> createInstructor(@RequestBody Instructor instructor) {
        Instructor saved = schoolService.createInstructor(instructor);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * f. Lister les Instructors par nom
     * GET http://localhost:8080/api/instructors?lastName=Neji
     */
    @GetMapping("/instructors")
    public ResponseEntity<List<Instructor>> getInstructors(
            @RequestParam(required = false) String lastName) {
        if (lastName != null && !lastName.isBlank()) {
            return ResponseEntity.ok(schoolService.getInstructorsByName(lastName));
        }
        return ResponseEntity.ok(schoolService.getAllInstructors());
    }

    /**
     * g. Récupérer un Instructor par id
     * GET http://localhost:8080/api/instructors/{id}
     */
    @GetMapping("/instructors/{id}")
    public ResponseEntity<Instructor> getInstructorById(@PathVariable Long id) {
        return ResponseEntity.ok(schoolService.getInstructorById(id));
    }

    // ═══════════════════════════════════════════════════
    //  COURSE
    // ═══════════════════════════════════════════════════

    /**
     * h. Récupérer un Course par id
     * GET http://localhost:8080/api/courses/{id}
     */
    @GetMapping("/courses/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable Long id) {
        return ResponseEntity.ok(schoolService.getCourseById(id));
    }

    /**
     * i. Lister les Courses d'un Instructor par son id
     * GET http://localhost:8080/api/instructors/{id}/courses
     */
    @GetMapping("/instructors/{id}/courses")
    public ResponseEntity<List<Course>> getCoursesByInstructor(@PathVariable Long id) {
        return ResponseEntity.ok(schoolService.getCoursesByInstructor(id));
    }

    /**
     * j. Ajouter un nouveau Course à un Instructor existant
     * POST http://localhost:8080/api/instructors/{id}/courses
     *
     * Body JSON :
     * {
     *   "title": "Design Patterns",
     *   "description": "GoF patterns",
     *   "credits": 2
     * }
     */
    @PostMapping("/instructors/{id}/courses")
    public ResponseEntity<Course> addCourseToInstructor(@PathVariable Long id,
                                                        @RequestBody Course course) {
        Course saved = schoolService.addCourseToInstructor(id, course);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // ═══════════════════════════════════════════════════
    //  GESTION DES ERREURS (global handler)
    // ═══════════════════════════════════════════════════
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleNotFound(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
}
