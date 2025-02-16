package fr.uge.booqin.controller.book;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class FileSizeExceptionHandler {
    private final String maxImageSize;
    private final MessageSource messageSource;

    public FileSizeExceptionHandler(@Value("${spring.servlet.multipart.max-file-size}") String maxImageSize, MessageSource messageSource) {
        this.maxImageSize = maxImageSize;
        this.messageSource = messageSource;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxSizeException(MaxUploadSizeExceededException exc, RedirectAttributes redirectAttributes) {
        var errorMessage = messageSource.getMessage(
                "book.form.register.cover.error.maxSize",
                new Object[]{maxImageSize},
                LocaleContextHolder.getLocale()
        );
        redirectAttributes.addFlashAttribute("fileSizeError", errorMessage);
        return "redirect:/register-book-form";
    }
}