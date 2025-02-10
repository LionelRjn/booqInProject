package fr.uge.booqin.controller.book;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = EachSizeValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface EachSize {
    int min() default 0;
    int max() default Integer.MAX_VALUE;
    String message() default "Each element must be between {min} and {max} characters long.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}