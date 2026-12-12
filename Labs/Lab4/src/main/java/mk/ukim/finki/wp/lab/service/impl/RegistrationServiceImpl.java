package mk.ukim.finki.wp.lab.service.impl;

import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.RegistrationRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final WorkshopRepository workshopRepository;

    public RegistrationServiceImpl(RegistrationRepository registrationRepository, WorkshopRepository workshopRepository) {
        this.registrationRepository = registrationRepository;
        this.workshopRepository = workshopRepository;
    }

    @Override
    @Transactional
    public void register(Long workshopId, String participantName, String email, int numSeats, String username) {
        if (workshopId == null || isBlank(participantName) || isBlank(email) || numSeats < 1 || isBlank(username)) {
            throw new IllegalArgumentException("Invalid parameters");
        }

        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() -> new IllegalArgumentException("Workshop not found"));

        // Check for duplicate registration
        if (registrationRepository.existsByUsernameAndWorkshop_Id(username, workshopId)) {
            throw new IllegalArgumentException("Already registered for this workshop");
        }

        if (numSeats > workshop.getCapacity()) {
            throw new IllegalArgumentException("Not enough free seats");
        }

        // Create registration using setters to avoid constructor argument issues
        Registration registration = new Registration();
        registration.setWorkshop(workshop);
        registration.setParticipantName(participantName);
        registration.setEmail(email);
        registration.setNumSeats(numSeats);
        registration.setUsername(username);

        registrationRepository.save(registration);

        // Decrease capacity
        workshop.setCapacity(workshop.getCapacity() - numSeats);
        workshopRepository.save(workshop);
    }

    @Override
    public List<Registration> findAllByUsername(String username) {
        return registrationRepository.findAllByUsername(username);
    }

    @Override
    @Transactional
    public void cancel(Long registrationId, String username) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new IllegalArgumentException("Registration not found"));

        // Security check: ensure the user owns this registration
        if (!registration.getUsername().equals(username)) {
            throw new org.springframework.security.access.AccessDeniedException("Not your registration");
        }

        Workshop workshop = registration.getWorkshop();
        // Return seats to workshop
        workshop.setCapacity(workshop.getCapacity() + registration.getNumSeats());
        workshopRepository.save(workshop);

        registrationRepository.delete(registration);
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}