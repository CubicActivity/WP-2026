package mk.ukim.finki.wp.lab.web.controller;

import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.RegistrationRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/my-workshops")
public class InstructorDashboardController {

    private final WorkshopRepository workshopRepository;
    private final RegistrationRepository registrationRepository;
    private final WorkshopService workshopService;

    public InstructorDashboardController(WorkshopRepository workshopRepository,
                                         RegistrationRepository registrationRepository,
                                         WorkshopService workshopService) {
        this.workshopRepository = workshopRepository;
        this.registrationRepository = registrationRepository;
        this.workshopService = workshopService;
    }

    @GetMapping
    public String getMyWorkshops(Authentication authentication, Model model) {
        String username = authentication.getName();
        List<Workshop> workshops = workshopRepository.findAllByInstructor_Username(username);
        model.addAttribute("workshops", workshops);
        return "myWorkshops";
    }

    @GetMapping("/{id}/participants")
    public String getParticipants(@PathVariable Long id, Authentication authentication, Model model) {
        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!workshopService.canEdit(id, username, isAdmin)) {
            throw new AccessDeniedException("Access denied");
        }

        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workshop not found"));
        List<Registration> participants = registrationRepository.findAllByWorkshop_Id(id);

        model.addAttribute("workshop", workshop);
        model.addAttribute("participants", participants);
        return "participants";
    }
}