package mk.ukim.finki.wp.lab.web.controller;

import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;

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
                                      HttpServletRequest request) {
        String username = request.getRemoteUser();

        try {
            registrationService.register(workshopId, participantName, email, numSeats, username);
            return "redirect:/workshops?success=true";
        } catch (IllegalArgumentException e) {
            // Redirect back with encoded error message
            return "redirect:/workshops?errorMessage=" +
                    java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }
}