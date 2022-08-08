package com.webflux.model.validator;

import am.ik.yavi.core.ConstraintViolation;
import lombok.Getter;

import java.util.List;

@Getter
public class ValidationException extends RuntimeException {
    private final List<ConstraintViolation> violations;

    public ValidationException(List<ConstraintViolation> violations) {
        this.violations = violations;
    }

    @Override
    public String toString() {
        return violations.toString();
    }
}
