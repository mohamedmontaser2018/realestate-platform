package com.realestate.platform.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Notification seam for the core lifecycle events (reservation confirmed,
 * contract signed, payment recorded). This deployment logs the event -
 * wiring an actual email/SMS/push provider here is a drop-in replacement
 * that does not touch any calling service, since callers only depend on
 * this interface-shaped contract.
 */
@Service
@Slf4j
public class NotificationService {

    public void notify(NotificationEvent event) {
        // Deliberately best-effort and side-effect-free beyond logging: a
        // notification failure must never roll back or block the business
        // transaction that triggered it.
        log.info("[notification] {} -> {} : {}", event.type(), event.recipientDescription(), event.message());
    }
}
