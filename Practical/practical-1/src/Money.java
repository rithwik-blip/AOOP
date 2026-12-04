package waypoint.model;

import java.util.*;

/** VALUE OBJECT. Exact money. */
public final class Money implements Comparable<Money> {
    private final long paise;
    private final Currency currency;

    private Money(long paise, Currency currency) {
        this.paise = paise;
        this.currency = Objects.requireNonNull(currency, "Currency must not be null");
    }

    public static Money ofMinor(long amount, Currency currency) {
        return new Money(amount, currency);
    }

    public static Money rupees(long rupees) {
        return new Money(Math.multiplyExact(rupees, 100L), Currency.getInstance("INR"));
    }

    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(Math.addExact(this.paise, other.paise), this.currency);
    }

    public Money minus(Money other) {
        requireSameCurrency(other);
        return new Money(Math.subtractExact(this.paise, other.paise), this.currency);
    }

    public Money times(int factor) {
        return new Money(Math.multiplyExact(this.paise, factor), this.currency);
    }

    public boolean isNegative() {
        return paise < 0;
    }

    @Override
    public int compareTo(Money other) {
        requireSameCurrency(other);
        return Long.compare(this.paise, other.paise);
    }

    public List<Money> allocate(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("n must be positive: " + n);
        }
        long base = paise / n;
        long remainder = paise % n;
        int step = remainder >= 0 ? 1 : -1;
        long absRem = Math.abs(remainder);

        List<Money> shares = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            long share = base + (i < absRem ? step : 0);
            shares.add(new Money(share, currency));
        }
        return Collections.unmodifiableList(shares);
    }

    private void requireSameCurrency(Money other) {
        Objects.requireNonNull(other, "Other money must not be null");
        if (!this.currency.equals(other.currency)) {
            throw new CurrencyMismatch(
                "Currency mismatch: " + this.currency.getCurrencyCode() + " vs " + other.currency.getCurrencyCode()
            );
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Money other)) return false;
        return paise == other.paise && currency.equals(other.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paise, currency);
    }

    @Override
    public String toString() {
        return currency.getCurrencyCode() + " " + (paise / 100) + "." + String.format("%02d", Math.abs(paise % 100));
    }
}
