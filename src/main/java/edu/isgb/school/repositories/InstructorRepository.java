package edu.isgb.school.repositories;

import edu.isgb.school.entities.Instructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InstructorRepository extends JpaRepository<Instructor, Long> {

    /**
     * Recherche les instructeurs dont le nom de famille contient le paramètre
     * (insensible à la casse). Méthode dérivée Spring Data JPA.
     */
    List<Instructor> findByLastNameContainingIgnoreCase(String lastName);
}
