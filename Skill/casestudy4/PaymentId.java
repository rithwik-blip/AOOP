package casestudy4;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object representing a strongly-typed, immutable Payment ID.
 */
public record PaymentId(String value) {
    public PaymentId {
        Objects.requireNonNull(value, "Payment ID cannot be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("Payment ID cannot be blank");
        }
    }

    public static PaymentId of(String value) {
        return new PaymentId(value);
    }

    public static PaymentId generate() {
        return new PaymentId("PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
    }

    @Override
    public String toString() {
        return value;
    }
}
