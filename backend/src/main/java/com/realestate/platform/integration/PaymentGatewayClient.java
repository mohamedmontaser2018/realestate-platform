package com.realestate.platform.integration;

import java.math.BigDecimal;

/**
 * Seam for an external payment gateway/processor (Stripe, Paymob, a bank
 * payment API, etc). PaymentService's guarded-update collection flow does
 * NOT depend on this - payments are recorded as already-settled funds
 * (bank transfer, cash, check) per the spec's payments.payment_method
 * field. This interface is where online/card payment capture would plug
 * in as an additional payment_method, without touching the core
 * concurrency-safe recording logic.
 */
public interface PaymentGatewayClient {

    PaymentGatewayResult charge(String customerReference, BigDecimal amount, String currency);

    record PaymentGatewayResult(boolean successful, String gatewayReference, String message) {
    }
}
