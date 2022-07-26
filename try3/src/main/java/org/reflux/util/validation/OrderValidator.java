package org.reflux.util.validation;

import org.reflux.bookstore.document.Address;
import org.reflux.bookstore.document.Order;
import org.springframework.validation.Errors;
import org.springframework.validation.ValidationUtils;
import org.springframework.validation.Validator;

public class OrderValidator implements Validator {

    @Override
    public boolean supports(Class<?> clazz) {
        return (Order.class).isAssignableFrom(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        var order = (Order) target;
        validateAddress(order.getShippingAddress(), errors, "shippingAddress");
        if (!order.isBillingSameAsShipping()) {
            validateAddress(order.getShippingAddress(), errors, "billingAddress");
        }

    }

    private void validateAddress(Address address, Errors errors, String type) {
        ValidationUtils.rejectIfEmpty(errors, type + ".street", "required", new Object[]{"Street"});
        ValidationUtils.rejectIfEmpty(errors, type + ".city", "required", new Object[]{"City"});
        ValidationUtils.rejectIfEmpty(errors, type + ".country", "required", new Object[]{"Country"});

    }

}
