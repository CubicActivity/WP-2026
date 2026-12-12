package mk.ukim.finki.wp.lab.repository;

import mk.ukim.finki.wp.lab.model.Workshop;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {

    // Required by Lab 4 Section 8 - Instructor Dashboard
    List<Workshop> findAllByInstructor_Username(String username);
}