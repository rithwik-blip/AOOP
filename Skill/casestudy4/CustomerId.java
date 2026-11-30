package casestudy4;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value Object representing a customer / order identifier.
 */
public record CustomerId(String value) {
    private static final Pattern PATTERN = Pattern.compile("^[A-Za-z0-9_-]{3,30}$");

    public CustomerId {
        Objects.requireNonNull(value, "CustomerId cannot be null");
        if (!PATTERN.matcher(value.trim()).matches()) {
            throw new IllegalArgumentException("Invalid CustomerId format: " + value);
        }
    }

    public static CustomerId of(String value) {
        return new CustomerId(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
