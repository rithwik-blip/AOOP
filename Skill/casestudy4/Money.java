package casestudy4;

import java.util.Objects;

/**
 * Value Object representing a monetary amount in cents/paise (integer currency units).
 * Enforces strictly positive values (non-zero, non-negative).
 */
public record Money(long amountInCents, String currency) {
    public Money {
        if (amountInCents <= 0) {
            throw new IllegalArgumentException("Payment amount must be strictly positive (> 0), got: " + amountInCents);
        }
        Objects.requireNonNull(currency, "Currency code cannot be null");
        if (currency.isBlank() || currency.length() != 3) {
            throw new IllegalArgumentException("Currency must be a valid 3-letter ISO code, got: " + currency);
        }
    }

    public static Money of(long amountInCents, String currency) {
        return new Money(amountInCents, currency.toUpperCase());
    }

    public static Money inRupees(double rupees) {
        if (rupees <= 0.0) {
            throw new IllegalArgumentException("Rupee amount must be strictly positive (> 0.0)");
        }
        return new Money(Math.round(rupees * 100.0), "INR");
    }

    @Override
    public String toString() {
        return String.format("%s %.2f", currency, amountInCents / 100.0);
    }
}
