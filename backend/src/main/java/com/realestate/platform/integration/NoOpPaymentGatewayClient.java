package com.realestate.platform.integration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Default implementation: no real gateway is configured in this
 * deployment, so charges are logged and reported as successful. Swap this
 * bean for a real client (e.g. StripePaymentGatewayClient) when a gateway
 * is integrated - nothing else in the codebase needs to change.
 */
@Component
@Slf4j
public class NoOpPaymentGatewayClient implements PaymentGatewayClient {

    @Override
    public PaymentGatewayResult charge(String customerReference, BigDecimal amount, String currency) {
        String reference = "NOOP-" + UUID.randomUUID();
        log.info("[payment-gateway:noop] charge {} {} for {} -> {}", amount, currency, customerReference, reference);
        return new PaymentGatewayResult(true, reference, "Simulated by NoOpPaymentGatewayClient");
    }
}
