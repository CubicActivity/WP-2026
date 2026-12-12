package mk.ukim.finki.wp.lab.repository;

import mk.ukim.finki.wp.lab.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    // Finds all registrations for a specific user
    List<Registration> findAllByUsername(String username);

    // Finds all registrations for a specific workshop
    List<Registration> findAllByWorkshop_Id(Long workshopId);

    // Checks if a user is already registered for a specific workshop
    boolean existsByUsernameAndWorkshop_Id(String username, Long workshopId);
}