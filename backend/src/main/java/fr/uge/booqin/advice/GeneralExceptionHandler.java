package fr.uge.booqin.controller.book;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

/// A global exception handler for file upload size violations.
///
/// ## Description
/// This class handles `MaxUploadSizeExceededException`, which occurs when a file exceeds the configured
/// maximum upload size (`spring.servlet.multipart.max-file-size`) in application properties. When this exception is thrown, the user
/// is redirected back to the book registration form with an appropriate error message.
@ControllerAdvice
public class GeneralExceptionHandler {
    private final String maxImageSize;
    private final MessageSource messageSource;

    /// Initializes the exception handler with the max file size and a message source for localization.
    ///
    /// @param maxImageSize The maximum allowed file size, injected from application properties.
    /// @param messageSource The message source for retrieving localized error messages.
    public GeneralExceptionHandler(@Value("${spring.servlet.multipart.max-file-size}") String maxImageSize, MessageSource messageSource) {
        this.maxImageSize = maxImageSize;
        this.messageSource = messageSource;
    }

    /// Handles `MaxUploadSizeExceededException` when a file is too large.
    ///
    /// ## Behavior
    /// - Retrieves a localized error message from `messageSource`.
    /// - Adds the error message as a flash attribute (`fileSizeError`).
    /// - Redirects the user to the `/register-book-form` page.
    ///
    /// @param exc The thrown exception indicating file size exceeded.
    /// @param redirectAttributes Flash attributes to pass error messages to the redirected page.
    /// @return A redirect string to `"register-book-form"`.
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Object handleMaxSizeException(MaxUploadSizeExceededException exc, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        var errorMessage = messageSource.getMessage(
                "book.form.register.cover.error.maxSize",
                new Object[]{maxImageSize},
                LocaleContextHolder.getLocale()
        );
        /*
        It should be possible to create two ControllerAdvice for this exception :
        @ControllerAdvice(annotations = Controller.class) -> String
        @RestControllerAdvice(annotations = RestController.class) -> ResponseEntity<Map<String, String>>

        I tried, but only one of them is picked up for both clients (and I got this result by removing both annotations arguments,
        else it doesn't work at all)
         */
        var requestUri = request.getRequestURI();
        if (requestUri.startsWith("/api/")) {
            return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(Map.of("cover", errorMessage));
        }
        redirectAttributes.addFlashAttribute("fileSizeError", errorMessage);
        return "redirect:/register-book-form";
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Object handleE(HttpMessageNotReadableException exc, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        throw new IllegalStateException();
    }
}