package mk.ukim.finki.wp.lab.web.controller;

import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/my-registrations")
public class MyRegistrationsController {

    private final RegistrationService registrationService;

    public MyRegistrationsController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping
    public String getMyRegistrations(Authentication authentication, Model model) {
        String username = authentication.getName();
        List<Registration> registrations = registrationService.findAllByUsername(username);
        model.addAttribute("registrations", registrations);
        return "myRegistrations";
    }

    @PostMapping("/{id}/cancel")
    public String cancelRegistration(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        registrationService.cancel(id, username);
        return "redirect:/my-registrations";
    }
}