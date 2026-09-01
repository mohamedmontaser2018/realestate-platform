package com.realestate.platform.notification;

public record NotificationEvent(String type, String recipientDescription, String message) {

    public static NotificationEvent reservationConfirmed(Long customerId, Long unitId) {
        return new NotificationEvent("RESERVATION_CONFIRMED", "customer#" + customerId,
                "Unit #" + unitId + " has been reserved for you.");
    }

    public static NotificationEvent contractSigned(Long customerId, String contractNumber) {
        return new NotificationEvent("CONTRACT_SIGNED", "customer#" + customerId,
                "Contract " + contractNumber + " has been signed and the installment schedule generated.");
    }

    public static NotificationEvent paymentRecorded(Long installmentId, String amount) {
        return new NotificationEvent("PAYMENT_RECORDED", "installment#" + installmentId,
                "A payment of " + amount + " has been recorded.");
    }
}
