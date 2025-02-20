package fr.uge.booqin.controller.book;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Set;

/// A validator for the `@EachSize` annotation, ensuring that each element in a `Set<String>`
/// adheres to the specified size constraints.
///
/// @see EachSize
public class EachSizeValidator implements ConstraintValidator<EachSize, Set<String>> {

    private int min;
    private int max;

    /// Initializes the validator with the constraints defined in the `@EachSize` annotation.
    ///
    /// @param constraintAnnotation The annotation containing the min and max length constraints.
    @Override
    public void initialize(EachSize constraintAnnotation) {
        this.min = constraintAnnotation.min();
        this.max = constraintAnnotation.max();
    }

    /// Validates that all elements in the set meet the required length constraints.
    ///
    /// This method checks that:
    /// - Each string in the set is **not null**.
    /// - Each string's **trimmed length** falls within the defined `min` and `max` range.
    /// - If the set itself is `null`, validation **passes** (assumed as "not present").
    ///
    /// @param values The set of strings to validate.
    /// @param context The validation context.
    /// @return `true` if valid, `false` otherwise.
    @Override
    public boolean isValid(Set<String> values, ConstraintValidatorContext context) {
        if (values == null) {
            return true;
        }

        for (var value : values) {
            if (value == null) {
                return false;
            }
            var trimmed = value.trim();
            if (trimmed.length() < min || trimmed.length() > max) {
                return false;
            }
        }
        return true;
    }
}