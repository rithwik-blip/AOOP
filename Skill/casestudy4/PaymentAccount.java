package casestudy4;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value Object representing a payment transaction account or token
 * (e.g., Credit Card masked number/token, UPI VPA ID, Net Banking customer bank ID).
 */
public record PaymentAccount(String accountIdentifier, String providerName) {
    private static final Pattern UPI_PATTERN = Pattern.compile("^[a-zA-Z0-9.\\-_]{2,49}@[a-zA-Z]{2,49}$");
    private static final Pattern CC_PATTERN = Pattern.compile("^[0-9]{13,19}$");

    public PaymentAccount {
        Objects.requireNonNull(accountIdentifier, "Account identifier cannot be null");
        Objects.requireNonNull(providerName, "Provider name cannot be null");
        if (accountIdentifier.isBlank()) {
            throw new IllegalArgumentException("Account identifier cannot be blank");
        }
    }

    public static PaymentAccount forCreditCard(String cardNumber) {
        String clean = cardNumber.replaceAll("[ -]", "");
        if (!CC_PATTERN.matcher(clean).matches()) {
            throw new IllegalArgumentException("Invalid credit card number format: " + cardNumber);
        }
        String masked = "XXXX-XXXX-XXXX-" + clean.substring(clean.length() - 4);
        return new PaymentAccount(masked, "CREDIT_CARD");
    }

    public static PaymentAccount forUPI(String vpa) {
        if (!UPI_PATTERN.matcher(vpa.trim()).matches()) {
            throw new IllegalArgumentException("Invalid UPI VPA ID format: " + vpa);
        }
        return new PaymentAccount(vpa.trim().toLowerCase(), "UPI");
    }

    public static PaymentAccount forNetBanking(String bankCode, String accountRef) {
        if (bankCode == null || bankCode.isBlank() || accountRef == null || accountRef.isBlank()) {
            throw new IllegalArgumentException("Bank code and account reference must be specified");
        }
        return new PaymentAccount(bankCode.toUpperCase() + ":" + accountRef.trim(), "NET_BANKING");
    }

    @Override
    public String toString() {
        return providerName + "[" + accountIdentifier + "]";
    }
}
