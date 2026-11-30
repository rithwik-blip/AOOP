package casestudy4;

import java.time.Instant;
import java.util.Objects;

/**
 * Value Object representing the immutable result of a payment operation.
 * Guaranteed postcondition: Every valid result contains a non-null status, non-null transaction reference,
 * and a timestamp.
 */
public record PaymentReceipt(
        PaymentId paymentId,
        PaymentStatus status,
        String transactionReference,
        Money amount,
        Instant processedAt,
        String message
) {
    public PaymentReceipt {
        Objects.requireNonNull(paymentId, "PaymentId cannot be null in PaymentReceipt");
        Objects.requireNonNull(status, "PaymentStatus cannot be null in PaymentReceipt");
        Objects.requireNonNull(transactionReference, "TransactionReference cannot be null in PaymentReceipt");
        Objects.requireNonNull(amount, "Amount cannot be null in PaymentReceipt");
        Objects.requireNonNull(processedAt, "ProcessedAt timestamp cannot be null in PaymentReceipt");
        Objects.requireNonNull(message, "Message cannot be null in PaymentReceipt");
    }

    public boolean isSuccessful() {
        return status == PaymentStatus.SUCCESS;
    }
}
