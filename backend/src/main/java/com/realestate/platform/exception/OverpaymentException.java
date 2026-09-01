package com.realestate.platform.exception;

/**
 * Thrown when a payment would push an installment's paid_amount beyond its
 * amount (or when InstallmentRepository#tryApplyPayment's guarded update
 * returned 0 rows affected, meaning a concurrent payment already consumed
 * the remaining headroom).
 */
public class OverpaymentException extends RuntimeException {
    public OverpaymentException(String message) {
        super(message);
    }
}
