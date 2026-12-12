package mk.ukim.finki.wp.lab.web.controller;

import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/registration")
    public String registerForWorkshop(@RequestParam Long workshopId,
                                      @RequestParam String participantName,
                                      @RequestParam String email,
                                      @RequestParam int numSeats,
                                      Authentication authentication) {

        String username = authentication.getName();

        try {
            registrationService.register(workshopId, participantName, email, numSeats, username);
            return "redirect:/workshops";
        } catch (IllegalArgumentException e) {
            return "redirect:/workshops?errorMessage=" +
                    URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }
}