package casestudy4;

import java.util.Objects;

/**
 * Value Object representing a validated Payment Request.
 * Enforces atomic creation of request data.
 */
public record PaymentRequest(
        PaymentId paymentId,
        CustomerId customerId,
        Money amount,
        PaymentAccount account,
        String orderId
) {
    public PaymentRequest {
        Objects.requireNonNull(paymentId, "PaymentId cannot be null");
        Objects.requireNonNull(customerId, "CustomerId cannot be null");
        Objects.requireNonNull(amount, "Payment amount cannot be null");
        Objects.requireNonNull(account, "PaymentAccount cannot be null");
        Objects.requireNonNull(orderId, "OrderId cannot be null");
        if (orderId.isBlank()) {
            throw new IllegalArgumentException("OrderId cannot be blank");
        }
    }

    public static PaymentRequest of(CustomerId customerId, Money amount, PaymentAccount account, String orderId) {
        return new PaymentRequest(PaymentId.generate(), customerId, amount, account, orderId);
    }
}
