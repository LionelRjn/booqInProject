package fr.uge.booqin.controller.book;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Set;

public class EachSizeValidator implements ConstraintValidator<EachSize, Set<String>> {

    private int min;
    private int max;

    @Override
    public void initialize(EachSize constraintAnnotation) {
        this.min = constraintAnnotation.min();
        this.max = constraintAnnotation.max();
    }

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