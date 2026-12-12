package mk.ukim.finki.wp.lab.web.controller;

import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.service.InstructorService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/workshops")
public class WorkshopController {

    private final WorkshopService workshopService;
    private final InstructorService instructorService;
    private final InstructorRepository instructorRepository;

    public WorkshopController(WorkshopService workshopService,
                              InstructorService instructorService,
                              InstructorRepository instructorRepository) {
        this.workshopService = workshopService;
        this.instructorService = instructorService;
        this.instructorRepository = instructorRepository;
    }

    @GetMapping
    public String getWorkshopsPage(@RequestParam(required = false) String text,
                                   @RequestParam(required = false) Double maxPrice,
                                   @RequestParam(required = false) Long instructorId,
                                   Authentication authentication,
                                   Model model) {

        // Handle anonymous users safely
        String currentUsername = authentication != null ? authentication.getName() : null;
        if ("anonymousUser".equals(currentUsername)) {
            currentUsername = null;
        }

        List<Workshop> workshops;
        if (text != null || maxPrice != null || instructorId != null) {
            workshops = workshopService.search(text, maxPrice);
            if (instructorId != null) {
                workshops = workshops.stream()
                        .filter(w -> w.getInstructor() != null && w.getInstructor().getId().equals(instructorId))
                        .toList();
            }
        } else {
            workshops = workshopService.listWorkshops();
        }

        model.addAttribute("workshops", workshops);
        model.addAttribute("currentUsername", currentUsername);
        model.addAttribute("instructors", instructorService.findAll());
        return "listWorkshops";
    }

    @GetMapping("/workshop-form")
    public String getAddWorkshopForm(Authentication authentication, Model model) {
        String username = authentication.getName();
        boolean isInstructor = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUCTOR"));

        if (isInstructor) {
            Instructor instructor = instructorRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));
            model.addAttribute("instructor", instructor);
            model.addAttribute("isInstructor", true);
        } else {
            model.addAttribute("instructors", instructorService.findAll());
            model.addAttribute("isInstructor", false);
        }
        return "workshop-form";
    }

    @PostMapping("/add")
    public String addWorkshop(@RequestParam String title,
                              @RequestParam String category,
                              @RequestParam Double price,
                              @RequestParam Integer capacity,
                              @RequestParam(required = false) Long instructorId,
                              Authentication authentication) {

        Instructor instructor;
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUCTOR"))) {
            instructor = instructorRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));
        } else {
            instructor = instructorService.getInstructorById(instructorId);
        }

        workshopService.addWorkshop(title, category, price, capacity, instructor);
        return "redirect:/workshops";
    }

    @GetMapping("/workshop-form/{id}")
    public String getEditWorkshopForm(@PathVariable Long id, Authentication authentication, Model model) {
        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!workshopService.canEdit(id, username, isAdmin)) {
            throw new AccessDeniedException("You cannot edit this workshop");
        }

        Workshop workshop = workshopService.getWorkshopById(id);
        boolean isInstructor = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUCTOR"));

        model.addAttribute("workshop", workshop);
        model.addAttribute("currentUsername", username);
        model.addAttribute("isInstructor", isInstructor);

        if (isInstructor) {
            Instructor instructor = instructorRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));
            model.addAttribute("instructor", instructor);
        } else {
            model.addAttribute("instructors", instructorService.findAll());
        }
        return "workshop-form";
    }

    @PostMapping("/edit/{id}")
    public String editWorkshop(@PathVariable Long id,
                               @RequestParam String title,
                               @RequestParam String category,
                               @RequestParam Double price,
                               @RequestParam Integer capacity,
                               @RequestParam(required = false) Long instructorId,
                               Authentication authentication) {

        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!workshopService.canEdit(id, username, isAdmin)) {
            throw new AccessDeniedException("You cannot edit this workshop");
        }

        Instructor instructor;
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUCTOR"))) {
            instructor = instructorRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));
        } else {
            instructor = instructorService.getInstructorById(instructorId);
        }

        workshopService.editWorkshop(id, title, category, price, capacity, instructor);
        return "redirect:/workshops";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/delete/{id}")
    public String deleteWorkshop(@PathVariable Long id) {
        workshopService.deleteWorkshop(id);
        return "redirect:/workshops";
    }
}