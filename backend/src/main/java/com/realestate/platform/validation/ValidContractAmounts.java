package com.realestate.platform.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Class-level constraint applied to ContractDto.Request: downPayment must
 * not exceed totalAmount. ContractService re-checks this defensively too
 * (never trust the boundary alone) but this gives callers a clean 400 with
 * a field-level message before the request even reaches the service layer.
 */
@Documented
@Constraint(validatedBy = ContractAmountsValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidContractAmounts {
    String message() default "downPayment must not exceed totalAmount";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
