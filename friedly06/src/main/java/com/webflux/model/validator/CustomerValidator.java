package com.webflux.model.validator;

import am.ik.yavi.builder.ValidatorBuilder;
import am.ik.yavi.constraint.CharSequenceConstraint;
import am.ik.yavi.core.ConstraintViolations;
import am.ik.yavi.core.Validator;
import com.webflux.model.Customer;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class CustomerValidator implements BaseValidator<Customer> {
    private final Validator<Customer> validator;

    public CustomerValidator() {
        this.validator = ValidatorBuilder.of(Customer.class)
                .constraint(Customer::getCompanyEmail, "companyEmail", c -> c.notBlank().email())
                .constraint(Customer::getCompanyName, "companyName", CharSequenceConstraint::notBlank)
                .constraint(Customer::getTaxId, "taxId", c -> c.pattern("\\d{3}-\\d{3}-\\d{2}-\\d{2}"))
                .build();
    }

    @Override
    public Mono<Customer> validate(Customer data) {
        ConstraintViolations constraintViolations = validator.validate(data);
        if (!constraintViolations.isValid()) {
            return Mono.error(new ValidationException(constraintViolations.violations()));
        }
        return Mono.just(data);
    }
}
