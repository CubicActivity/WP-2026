package mk.ukim.finki.wp.lab.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "WorkshopListServlet", urlPatterns = "")
public class WorkshopListServlet extends HttpServlet {

    private final WorkshopService workshopService;
    private final SpringTemplateEngine springTemplateEngine;

    public WorkshopListServlet(WorkshopService workshopService, SpringTemplateEngine springTemplateEngine) {
        this.workshopService = workshopService;
        this.springTemplateEngine = springTemplateEngine;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String textParam = req.getParameter("text");
        String maxPriceParam = req.getParameter("maxPrice");

        // празните параметри се третираат како null
        String text = (textParam == null || textParam.isBlank()) ? null : textParam;

        Double maxPrice = null;
        if (maxPriceParam != null && !maxPriceParam.isBlank()) {
            try {
                maxPrice = Double.parseDouble(maxPriceParam);
            } catch (NumberFormatException ignored) {
                // невалидна цена: не се филтрира по цена
            }
        }

        // ако е испратен барем еден од параметрите, се повикува search()
        boolean searchSubmitted = textParam != null || maxPriceParam != null;
        List<Workshop> workshops = searchSubmitted ? workshopService.search(text, maxPrice) : workshopService.listAll();

        IWebExchange webExchange = JakartaServletWebApplication.buildApplication(getServletContext()).buildExchange(req, resp);

        WebContext context = new WebContext(webExchange);
        context.setVariable("workshops", workshops);
        context.setVariable("errorMessage", req.getParameter("errorMessage"));
        context.setVariable("text", text);
        context.setVariable("maxPrice", maxPrice);

        resp.setContentType("text/html; charset=UTF-8");
        springTemplateEngine.process("listWorkshops.html", context, resp.getWriter());
    }
}