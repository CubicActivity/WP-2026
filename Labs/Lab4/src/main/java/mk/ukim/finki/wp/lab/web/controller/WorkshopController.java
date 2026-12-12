package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.service.InstructorService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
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
    public String getWorkshopsPage(HttpServletRequest request, Model model) {
        String currentUsername = request.getRemoteUser();

        // ✅ READ ERROR MESSAGE FROM URL QUERY PARAM
        String errorMessage = request.getParameter("errorMessage");
        if (errorMessage != null && !errorMessage.isBlank()) {
            model.addAttribute("errorMessage", errorMessage);
        }

        // Read search/filter params
        String textParam = request.getParameter("text");
        String maxPriceParam = request.getParameter("maxPrice");

        String text = (textParam == null || textParam.isBlank()) ? null : textParam;
        Double maxPrice = null;
        if (maxPriceParam != null && !maxPriceParam.isBlank()) {
            try {
                maxPrice = Double.parseDouble(maxPriceParam);
            } catch (NumberFormatException ignored) {}
        }

        List<Workshop> workshops;
        if (text != null || maxPrice != null) {
            workshops = workshopService.search(text, maxPrice);
        } else {
            workshops = workshopService.listWorkshops();
        }

        model.addAttribute("workshops", workshops);
        model.addAttribute("currentUsername", currentUsername);
        model.addAttribute("instructors", instructorService.findAll());

        return "listWorkshops";
    }

    @GetMapping("/workshop-form")
    public String getAddWorkshopForm(HttpServletRequest request, Model model) {
        String username = request.getRemoteUser();
        boolean isInstructor = request.isUserInRole("ROLE_INSTRUCTOR");

        if (isInstructor) {
            Instructor instructor = instructorRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));
            model.addAttribute("instructor", instructor);
            model.addAttribute("isInstructor", true);
        } else {
            model.addAttribute("instructors", instructorService.findAll()); // ✅ FIXED
            model.addAttribute("isInstructor", false);
        }
        return "workshop-form";
    }

    @PostMapping("/add")
    public String addWorkshop(@RequestParam String title,
                              @RequestParam String category,      // ✅ Added
                              @RequestParam Double price,         // ✅ Added
                              @RequestParam Integer capacity,     // ✅ Added
                              @RequestParam(required = false) Long instructorId,
                              HttpServletRequest request) {

        Instructor instructor;
        if (request.isUserInRole("ROLE_INSTRUCTOR")) {
            instructor = instructorRepository.findByUsername(request.getRemoteUser())
                    .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));
        } else {
            instructor = instructorService.getInstructorById(instructorId);
        }

        // Pass ALL fields to service - no more hardcoded "General"
        workshopService.addWorkshop(title, category, price, capacity, instructor);
        return "redirect:/workshops";
    }

    @GetMapping("/workshop-form/{id}")
    public String getEditWorkshopForm(@PathVariable Long id,
                                      HttpServletRequest request,
                                      Model model) {
        String username = request.getRemoteUser();
        boolean isAdmin = request.isUserInRole("ROLE_ADMIN");

        if (!workshopService.canEdit(id, username, isAdmin)) {
            throw new AccessDeniedException("You cannot edit this workshop");
        }

        Workshop workshop = workshopService.getWorkshopById(id);
        boolean isInstructor = request.isUserInRole("ROLE_INSTRUCTOR");

        model.addAttribute("workshop", workshop);
        model.addAttribute("currentUsername", username);
        model.addAttribute("isInstructor", isInstructor);

        if (isInstructor) {
            Instructor instructor = instructorRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));
            model.addAttribute("instructor", instructor);
        } else {
            model.addAttribute("instructors", instructorService.findAll()); // ✅ FIXED HERE TOO
        }
        return "workshop-form";
    }

    @PostMapping("/edit/{id}")
    public String editWorkshop(@PathVariable Long id,
                               @RequestParam String title,
                               @RequestParam String category,      // ✅ Added
                               @RequestParam Double price,         // ✅ Added
                               @RequestParam Integer capacity,     // ✅ Added
                               @RequestParam(required = false) Long instructorId,
                               HttpServletRequest request) {

        String username = request.getRemoteUser();
        boolean isAdmin = request.isUserInRole("ROLE_ADMIN");

        // Security check before saving
        if (!workshopService.canEdit(id, username, isAdmin)) {
            throw new AccessDeniedException("You cannot edit this workshop");
        }

        Instructor instructor;
        if (request.isUserInRole("ROLE_INSTRUCTOR")) {
            // Instructors CANNOT change the instructor of their workshop
            instructor = instructorRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));
        } else {
            // Admins can reassign to any instructor
            instructor = instructorService.getInstructorById(instructorId);
        }

        // Pass ALL updated fields to service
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