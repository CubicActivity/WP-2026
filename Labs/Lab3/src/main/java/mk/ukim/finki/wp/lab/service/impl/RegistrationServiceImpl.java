package mk.ukim.finki.wp.lab.service.impl;

import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.RegistrationRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public Registration register(String workshopTitle, String participantName, String participantEmail, int numberOfSeats) {

        if (isBlank(workshopTitle) || isBlank(participantName) || isBlank(participantEmail) || numberOfSeats < 1) {
            throw new IllegalArgumentException("Invalid parameters");
        }

        Workshop workshop = workshopRepository.findByTitle(workshopTitle)
                .orElseThrow(() -> new IllegalArgumentException("Workshop not found"));

        if (numberOfSeats > workshop.getCapacity()) {
            throw new IllegalArgumentException("Not enough free seats");
        }

        // decrease free seats and persist the changed workshop
        workshop.setCapacity(workshop.getCapacity() - numberOfSeats);
        workshopRepository.save(workshop);

        // the registration now references the workshop itself, not its title
        Registration registration = new Registration(workshop, participantName, participantEmail, numberOfSeats);
        return registrationRepository.save(registration);
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}