package mk.ukim.finki.wp.lab.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(name = "RegistrationServlet", urlPatterns = "/servlet/registration")
public class RegistrationServlet extends HttpServlet {

    private final RegistrationService registrationService;
    private final SpringTemplateEngine springTemplateEngine;

    public RegistrationServlet(RegistrationService registrationService, SpringTemplateEngine springTemplateEngine) {
        this.registrationService = registrationService;
        this.springTemplateEngine = springTemplateEngine;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String workshopTitle = req.getParameter("workshopTitle");
        String participantName = req.getParameter("participantName");
        String participantEmail = req.getParameter("participantEmail");
        String numSeatsParam = req.getParameter("numSeats");

        // Get the logged-in username from Spring Security
        String username = req.getRemoteUser();

        try {
            int numSeats = Integer.parseInt(numSeatsParam);

            // Note: If your service now requires Long ID, you should get workshopId from the form
            // For now, assuming you might still be using title or have updated the form to send ID
            // If using ID: Long workshopId = Long.parseLong(req.getParameter("workshopId"));

            // This call now matches the updated service signature (void return)
            // If you are still using title, you might need to find the ID first or update the service
            // to accept title again (but Lab 4 prefers IDs).

            // TEMPORARY FIX: If you haven't updated the form to send ID yet,
            // you might need to keep the old service method or find the workshop by title here.
            // But based on our previous steps, let's assume you are moving to ID:

            String workshopIdParam = req.getParameter("workshopId");
            if (workshopIdParam != null) {
                Long workshopId = Long.parseLong(workshopIdParam);
                registrationService.register(workshopId, participantName, participantEmail, numSeats, username);
            } else {
                // Fallback if you are still using titles (not recommended for Lab 4)
                // You would need a WorkshopRepository here to find by title
                throw new IllegalArgumentException("Workshop ID is required");
            }

            // Redirect to success
            resp.sendRedirect("/servlet/workshops?success=true");

        } catch (IllegalArgumentException e) {
            // Catches NumberFormatException AND service logic errors
            resp.sendRedirect("/servlet/workshops?errorMessage=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8));
        }
    }
}