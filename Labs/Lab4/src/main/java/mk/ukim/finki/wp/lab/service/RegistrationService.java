package mk.ukim.finki.wp.lab.service;

import mk.ukim.finki.wp.lab.model.Registration;
import java.util.List;

public interface RegistrationService {

    // Updated signature for Lab 4
    void register(Long workshopId, String participantName, String email, int numSeats, String username);

    // New methods for Lab 4
    List<Registration> findAllByUsername(String username);

    void cancel(Long registrationId, String username);
}