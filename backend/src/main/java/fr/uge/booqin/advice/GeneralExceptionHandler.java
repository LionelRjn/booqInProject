package fr.uge.booqin.advice;

import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

/*
It should be possible to create two ControllerAdvice to manage exceptions :
@ControllerAdvice(annotations = Controller.class) -> String
@RestControllerAdvice(annotations = RestController.class) -> ResponseEntity<?>

I tried, but only one of them is picked up for both clients (and I got this result by removing both annotations arguments,
else it doesn't work at all)
*/

/// A global exception handler that manages various exceptions related to Controller and RestController.
@ControllerAdvice
public class GeneralExceptionHandler {
    private final String maxImageSize;
    private final MessageSource messageSource;

    /// Initializes the exception handler with configuration properties.
    ///
    /// @param maxImageSize The maximum allowed file size, injected from application properties.
    /// @param messageSource The message source for retrieving localized error messages.
    public GeneralExceptionHandler(@Value("${spring.servlet.multipart.max-file-size}") String maxImageSize, MessageSource messageSource) {
        this.maxImageSize = maxImageSize;
        this.messageSource = messageSource;
    }

    /// Handles `MaxUploadSizeExceededException` when a file exceeds the allowed size.
    ///
    /// ## Behavior
    /// - If the request is an API call (`/api/`), returns a `413 Payload Too Large` response.
    /// - Otherwise, redirects the user to the book registration form with an error message.
    ///
    /// @param exc The thrown exception indicating file size exceeded.
    /// @param request The HTTP request that caused the exception.
    /// @param redirectAttributes Flash attributes to pass error messages to the redirected page.
    /// @return A response entity for API calls or a redirect for Controller requests.
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Object handleMaxSizeException(MaxUploadSizeExceededException exc, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        var errorMessage = messageSource.getMessage(
                "book.form.register.cover.error.maxSize",
                new Object[]{maxImageSize},
                LocaleContextHolder.getLocale()
        );
        var requestUri = request.getRequestURI();
        if (requestUri.startsWith("/api/")) {
            return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(Map.of("cover", errorMessage));
        }
        redirectAttributes.addFlashAttribute("fileSizeError", errorMessage);
        return "redirect:/register-book-form";
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Object handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException exc, HttpServletRequest request) {
        // TODO When manually set the id parameter in the browser url of an endpoint with for exemple a string
        //  example : GET /books/toto
        throw exc;
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Object handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException exc, HttpServletRequest request) {
        // TODO When manually accessing an hidden endpoint normally used in a form (like telling the number of books we want to lend)
        //  Or when a request parameters doesn't match with the endpoint signature in the Controller
        //  The annotations validation doesn't work, for example when sending a string instead on an int in a DTO, this exception is thrown
        //  instead of having the BidingResult containing the error.
        //  example : POST /books/lend/5
        throw new AssertionError(exc);
    }

    // When a getting for example a String instead of an int for a REST request
    /// Handles `HttpMessageNotReadableException` by extracting the mismatched field and returning an error response.
    /// This exception is raised during a call to the REST API, when a value type does not match the one expected by the server.
    ///
    /// @param exc The exception indicating unreadable request content.
    /// @return A `ResponseEntity<Map<String, String>>` containing the field error.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleHttpMessageNotReadable(HttpMessageNotReadableException exc) {
        var errorResponse = new HashMap<String, String>();

        if (exc.getCause() instanceof MismatchedInputException mismatchedEx && !mismatchedEx.getPath().isEmpty()) {
            var fieldName = mismatchedEx.getPath().get(0).getFieldName();
            var errorMessage = messageSource.getMessage(
                    "typeMismatch.bookInfos." + fieldName,
                    new Object[]{},
                    LocaleContextHolder.getLocale()
            );
            errorResponse.put(fieldName, errorMessage);
        }
        return ResponseEntity.badRequest().body(errorResponse);
    }

    // When an ISBN is invalid in the BookRestController /api/v1/register-book/{isbn}
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(ConstraintViolationException ex) {
        var errors = new HashMap<String, String>();
        ex.getConstraintViolations().forEach(violation ->
                errors.put("message", violation.getMessage()));
        return ResponseEntity.badRequest().body(errors);
    }
}