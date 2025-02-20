package fr.uge.booqin.controller.book;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// A custom validation annotation who ensures that every element in a collection has a length between the specified `min` and `max`
/// values. It is typically used for validating lists or sets of strings.
///
/// @see EachSizeValidator
@Constraint(validatedBy = EachSizeValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface EachSize {
    /// The minimum length for each element in the collection.
    /// Defaults to `0` if not specified.
    ///
    /// @return The minimum length allowed.
    int min() default 0;

    /// The maximum length for each element in the collection.
    /// Defaults to `Integer.MAX_VALUE` if not specified.
    ///
    /// @return The maximum length allowed.
    int max() default Integer.MAX_VALUE;

    /// The error message to be displayed if validation fails.
    /// Defaults to `"Each element must be between {min} and {max} characters long."`
    ///
    /// @return The validation message.
    String message() default "Each element must be between {min} and {max} characters long.";

    /// Defines the validation groups for constraint grouping.
    ///
    /// @return The validation groups.
    Class<?>[] groups() default {};

    /// Defines additional metadata that can be used by clients of the Jakarta Validation API.
    ///
    /// @return The payload classes.
    Class<? extends Payload>[] payload() default {};
}