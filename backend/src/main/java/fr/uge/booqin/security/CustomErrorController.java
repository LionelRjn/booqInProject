package fr.uge.booqin.security;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.DispatcherServlet;

@Controller
public class CustomErrorController implements ErrorController {

    @GetMapping("/error")
    public String handleError(HttpServletRequest request) {
        var status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);

        if (status != null) {
            var statusCode = Integer.parseInt(status.toString());

            if (statusCode == 404) {
                var e = (Exception) request.getAttribute(DispatcherServlet.EXCEPTION_ATTRIBUTE);
                System.out.println(e.getMessage() + " -> Redirection vers /home");
                return "redirect:/home";
            }
        }

        // Standard error page
        return "error";
    }
}
