package mk.ukim.finki.wp.lab.repository;

import mk.ukim.finki.wp.lab.model.Instructor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InstructorRepository extends JpaRepository<Instructor, Long> {

    // ADD THIS METHOD - Spring Data JPA auto-implements it
    Optional<Instructor> findByUsername(String username);
}