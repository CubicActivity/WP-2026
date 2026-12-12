package mk.ukim.finki.wp.lab.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.InstructorService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "WorkshopListServlet", urlPatterns = "/servlet/workshops")
public class WorkshopListServlet extends HttpServlet {

    private final WorkshopService workshopService;
    private final InstructorService instructorService;
    private final SpringTemplateEngine springTemplateEngine;

    public WorkshopListServlet(WorkshopService workshopService,
                               InstructorService instructorService,
                               SpringTemplateEngine springTemplateEngine) {
        this.workshopService = workshopService;
        this.instructorService = instructorService;
        this.springTemplateEngine = springTemplateEngine;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String textParam = req.getParameter("text");
        String maxPriceParam = req.getParameter("maxPrice");
        String instructorIdParam = req.getParameter("instructorId");

        // blank text is treated as null
        String text = (textParam == null || textParam.isBlank()) ? null : textParam;

        Double maxPrice = null;
        if (maxPriceParam != null && !maxPriceParam.isBlank()) {
            try {
                maxPrice = Double.parseDouble(maxPriceParam);
            } catch (NumberFormatException ignored) {
                // invalid price: do not filter by price
            }
        }

        Long instructorId = null;
        if (instructorIdParam != null && !instructorIdParam.isBlank()) {
            try {
                instructorId = Long.parseLong(instructorIdParam);
            } catch (NumberFormatException ignored) {
                // invalid id: do not filter by instructor
            }
        }

        List<Workshop> workshops;

        if (instructorId != null) {
            final Long filterInstructorId = instructorId;

            workshops = workshopService.listWorkshops().stream()
                    .filter(w -> w.getInstructor() != null &&
                            w.getInstructor().getId().equals(filterInstructorId))
                    .toList();
        } else if (text != null || maxPrice != null) {
            workshops = workshopService.search(text, maxPrice);
        } else {
            workshops = workshopService.listWorkshops();
        }

        IWebExchange webExchange = JakartaServletWebApplication
                .buildApplication(getServletContext())
                .buildExchange(req, resp);

        WebContext context = new WebContext(webExchange);
        context.setVariable("workshops", workshops);
        context.setVariable("instructors", instructorService.findAll());
        context.setVariable("selectedInstructorId", instructorId);
        context.setVariable("errorMessage", req.getParameter("errorMessage"));
        context.setVariable("currentUsername", req.getRemoteUser());

        resp.setContentType("text/html; charset=UTF-8");
        springTemplateEngine.process("listWorkshops.html", context, resp.getWriter());
    }
}