package fr.uge.booqin.controller.book;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import jakarta.validation.ConstraintValidatorContext;

import java.util.HashSet;
import java.util.Set;

import static org.mockito.Mockito.mock;

public class EachSizeValidatorTest {

    private EachSizeValidator validator;
    private ConstraintValidatorContext context;

    @BeforeEach
    public void setUp() {
        validator = new EachSizeValidator();
        context = mock(ConstraintValidatorContext.class); // On mocke le contexte de validation
    }

    private void initializeValidator(int min, int max) {
        EachSize annotation = new EachSize() {
            @Override
            public Class<? extends java.lang.annotation.Annotation> annotationType() {
                return EachSize.class;
            }

            @Override
            public int min() {
                return min;
            }

            @Override
            public int max() {
                return max;
            }

            @Override
            public String message() {
                return "Each element must be between {min} and {max} characters long.";
            }

            @Override
            public Class<?>[] groups() {
                return new Class[0];
            }

            @Override
            public Class<? extends jakarta.validation.Payload>[] payload() {
                return new Class[0];
            }
        };
        validator.initialize(annotation);
    }

    @Test
    public void shouldValidateWhenAllElementsAreWithinRange() {
        initializeValidator(2, 10);
        var validSet = Set.of("Hello", "Java", "Spring");

        var result = validator.isValid(validSet, context);

        Assertions.assertTrue(result);
    }

    @Test
    public void shouldInvalidateWhenAnElementIsTooShort() {
        initializeValidator(3, 10);
        var invalidSet = Set.of("Hi", "ValidString");

        var result = validator.isValid(invalidSet, context);

        Assertions.assertFalse(result);
    }

    @Test
    public void shouldInvalidateWhenAnElementIsTooLong() {
        initializeValidator(3, 10);
        var invalidSet = Set.of("Short", "ThisIsTooLong");

        var result = validator.isValid(invalidSet, context);

        Assertions.assertFalse(result);
    }

    @Test
    public void shouldInvalidateWhenAnElementIsNull() {
        initializeValidator(2, 10);
        var invalidSet = new HashSet<String>();
        invalidSet.add("Valid");
        invalidSet.add(null); // not valid with Set.of(...)
        invalidSet.add("Test");

        var result = validator.isValid(invalidSet, context);

        Assertions.assertFalse(result);
    }

    @Test
    public void shouldValidateWhenSetIsEmpty() {
        initializeValidator(2, 10);
        var emptySet = Set.<String>of();

        var result = validator.isValid(emptySet, context);

        Assertions.assertTrue(result);
    }

    @Test
    public void shouldValidateWhenSetIsNull() {
        initializeValidator(2, 10);

        var result = validator.isValid(null, context);

        Assertions.assertTrue(result);
    }
}
