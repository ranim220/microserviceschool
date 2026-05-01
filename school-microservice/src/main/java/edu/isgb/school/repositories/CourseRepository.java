package edu.isgb.school.repositories;

import edu.isgb.school.entities.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    /**
     * Retourne tous les cours d'un instructeur donné par son id.
     * Méthode dérivée Spring Data JPA (pas besoin d'écrire la requête JPQL).
     */
    List<Course> findByInstructorId(Long instructorId);
}
