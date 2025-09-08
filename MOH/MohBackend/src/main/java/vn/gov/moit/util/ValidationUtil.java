package vn.gov.moit.util;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;

import java.lang.reflect.Method;
import java.util.Set;

@Component
public class ValidationUtil {

    private final Validator validator;

    public ValidationUtil(Validator validator) {
        this.validator = validator;
    }

    public void validationObject(Object object) throws ConstraintViolationException {
        if (object == null) return;

        Set<ConstraintViolation<Object>> violations = this.validator.validate(object);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException("Validation failed", violations);
        }
    }

    public void validationObjectWithMethodArgumentException(Object object) throws MethodArgumentNotValidException {
        if (object == null) return;

        Set<ConstraintViolation<Object>> violations = this.validator.validate(object);

        if (!violations.isEmpty()) {
            BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(object, object.getClass().getSimpleName());

            for (ConstraintViolation<Object> violation : violations) {
                String fieldName = violation.getPropertyPath().toString();
                String errorMessage = violation.getMessage();
                bindingResult.addError(new FieldError(object.getClass().getSimpleName(), fieldName, errorMessage));
            }

            try {
                Method method = ValidationUtil.class.getMethod("validationObjectWithMethodArgumentException", Object.class);
                MethodParameter methodParameter = new MethodParameter(method, 0);
                throw new MethodArgumentNotValidException(methodParameter, bindingResult);
            } catch (NoSuchMethodException e) {
                throw new ConstraintViolationException("Validation failed", violations);
            }
        }
    }

    public void validationObjectWithCustomException(Object object) {
        if (object == null) return;

        Set<ConstraintViolation<Object>> violations = this.validator.validate(object);

        if (!violations.isEmpty()) {
            StringBuilder errorMessage = new StringBuilder("Validation failed: ");
            violations.forEach(violation ->
                errorMessage.append(violation.getPropertyPath()).append(" ").append(violation.getMessage()).append("; ")
            );
            throw new IllegalArgumentException(errorMessage.toString());
        }
    }

    public Set<ConstraintViolation<Object>> validate(Object object) {
        if (object == null) {
            return Set.of();
        }
        return this.validator.validate(object);
    }

    public boolean isValid(Object object) {
        return validate(object).isEmpty();
    }

    public void validateOrThrow(Object object, String exceptionMessage) {
        Set<ConstraintViolation<Object>> violations = validate(object);
        if (!violations.isEmpty()) {
            StringBuilder errorMessage = new StringBuilder(exceptionMessage).append(": ");
            violations.forEach(violation ->
                errorMessage.append(violation.getPropertyPath()).append(" ").append(violation.getMessage()).append("; ")
            );
            throw new IllegalArgumentException(errorMessage.toString());
        }
    }
}
