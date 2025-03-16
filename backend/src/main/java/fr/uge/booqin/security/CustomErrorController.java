package fr.uge.booqin.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.ErrorAttributes;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;

import java.util.Objects;

/// A custom error handler for handling HTTP errors in the application.
///
/// ## Endpoints
/// - `GET /error`: Handles errors and redirects based on the status code.
///
/// ## Dependencies
/// - {@link ErrorAttributes} : The object used to extract error details.
@Controller
public class CustomErrorController implements ErrorController {
    private static final boolean DEBUG = true;
    private static final Logger LOGGER = LoggerFactory.getLogger(CustomErrorController.class);
    private final ErrorAttributes errorAttributes;
    private final ErrorAttributeOptions errorAttributesOptions = ErrorAttributeOptions.of(ErrorAttributeOptions.Include.values());

    /// Initializes the error controller with the provided `ErrorAttributes`.
    ///
    /// @param errorAttributes The error attributes for extracting error details.
    public CustomErrorController(ErrorAttributes errorAttributes) {
        this.errorAttributes = Objects.requireNonNull(errorAttributes);
    }

    /// Handles HTTP errors and determines the response based on the debug mode.
    ///
    /// ## Behavior
    /// - Retrieves error details such as status, error message, and timestamp.
    /// - If `DEBUG` is enabled, adds detailed error attributes to the model.
    /// - If `DEBUG` is disabled:
    ///   - Redirects to `/home` for **404 Not Found** errors.
    ///   - Displays the `"error"` view for other errors.
    ///
    /// @param request The HTTP request containing error attributes.
    /// @param model The model storing attributes for the error page.
    /// @return A redirect to `/home` for 404 errors or the `error` view.
    @GetMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        var webRequest = new ServletWebRequest(request);
        var errorDetails = errorAttributes.getErrorAttributes(webRequest, errorAttributesOptions);

        var status = (Integer) errorDetails.get("status");

        model.addAttribute("status", status);
        model.addAttribute("error", errorDetails.get("error"));
        model.addAttribute("timestamp", errorDetails.get("timestamp"));
        model.addAttribute("message", errorDetails.get("message"));
        model.addAttribute("path", errorDetails.get("path"));

        if (DEBUG) {
            model.addAttribute("trace", errorDetails.get("trace"));
            return "error";
        } else {
            var httpStatus = status != null ? HttpStatus.valueOf(status) : HttpStatus.INTERNAL_SERVER_ERROR;
            return switch (httpStatus) {
                case NOT_FOUND -> {
                    LOGGER.warn("{} -> Redirection to /home", request.getRequestURI());
                    yield "redirect:/home";
                }
                default -> "error";
            };
        }
    }
}

