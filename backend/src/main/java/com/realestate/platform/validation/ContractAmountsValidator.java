package com.realestate.platform.validation;

import com.realestate.platform.dto.ContractDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ContractAmountsValidator implements ConstraintValidator<ValidContractAmounts, ContractDto.Request> {

    @Override
    public boolean isValid(ContractDto.Request request, ConstraintValidatorContext context) {
        if (request == null || request.totalAmount() == null || request.downPayment() == null) {
            return true; // let @NotNull handle nulls
        }
        return request.downPayment().compareTo(request.totalAmount()) <= 0;
    }
}
