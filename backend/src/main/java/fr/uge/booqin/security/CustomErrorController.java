package fr.uge.booqin.security;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.DispatcherServlet;

/// A custom error handler for handling HTTP errors in the application.
///
/// ## Endpoints
/// - `GET /error`: Handles errors and redirects based on the status code.
@Controller
public class CustomErrorController implements ErrorController {

    /// Handles HTTP errors and redirects based on the status code.
    ///
    /// ## Behavior
    /// - Extracts the HTTP status code from the request attributes.
    /// - If the status code is `404`, redirects the user to `/home`.
    /// - For other errors, returns the `"error"` view.
    ///
    /// @param request The HTTP request containing error details.
    /// @return A redirect to `/home` for 404 errors, otherwise the `"error"` view.
    @GetMapping("/error")
    public String handleError(HttpServletRequest request) {
        var status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);

        if (status != null) {
            var statusCode = Integer.parseInt(status.toString());

            if (statusCode == 404) {
                var e = (Exception) request.getAttribute(DispatcherServlet.EXCEPTION_ATTRIBUTE);
                System.err.println(e.getMessage() + " -> Redirection vers /home");
                return "redirect:/home";
            }
        }
        return "error";
    }
}
