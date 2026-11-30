package casestudy4;

import java.time.Instant;
import java.util.UUID;

/**
 * Implementation 2: UPI (Unified Payments Interface) Processor.
 * Dispatches real-time collect/push requests to National Payments Corporation router,
 * verifies VPA handle, and validates instant bank settlement.
 */
public class UpiPaymentProcessor extends AbstractPaymentProcessor {

    public UpiPaymentProcessor() {
        super("NPCI-UPI-Gateway-v3");
    }

    @Override
    protected PaymentReceipt executeGatewayPayment(PaymentRequest request) {
        if (!"UPI".equalsIgnoreCase(request.account().providerName())) {
            return new PaymentReceipt(
                    request.paymentId(),
                    PaymentStatus.FAILED,
                    "TXN-UPI-ERR-" + System.currentTimeMillis(),
                    request.amount(),
                    Instant.now(),
                    "Incompatible account type for UPI gateway: " + request.account().providerName()
            );
        }

        // UPI per-transaction limit check (₹100,000 max = 10,000,000 paise)
        long maxUpiLimitPaise = 10_000_000L;
        if (request.amount().amountInCents() > maxUpiLimitPaise) {
            return new PaymentReceipt(
                    request.paymentId(),
                    PaymentStatus.FAILED,
                    "UPI-ERR-LIMIT",
                    request.amount(),
                    Instant.now(),
                    "Amount exceeds regulatory per-transaction UPI ceiling of INR 100,000"
            );
        }

        String upiRrn = "UPI-RRN-" + (100000000000L + (long)(Math.random() * 899999999999L));

        return new PaymentReceipt(
                request.paymentId(),
                PaymentStatus.SUCCESS,
                upiRrn,
                request.amount(),
                Instant.now(),
                "UPI payment debited from VPA and settled instantly via NPCI switches"
        );
    }

    @Override
    protected PaymentReceipt executeGatewayRefund(PaymentReceipt original, Money refundAmount) {
        String refundRrn = "UPI-REV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new PaymentReceipt(
                original.paymentId(),
                PaymentStatus.REFUNDED,
                refundRrn,
                refundAmount,
                Instant.now(),
                "UPI instantaneous reversal credited to linked bank VPA"
        );
    }
}
