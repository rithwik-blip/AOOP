package casestudy4;

import java.time.Instant;
import java.util.Optional;

/**
 * Defective / Saboteur Payment Processor Implementation.
 * Intentionally violates multiple clauses of the PaymentProcessor contract:
 * 1. Postcondition Violation: Returns null PaymentReceipt or null transaction reference.
 * 2. Precondition Inconsistency: Silently swallows negative/zero amounts instead of failing loudly.
 * 3. Invariant Violation: Fails to record transactions in the ledger store (omits auditing / idempotency).
 * 4. Unexpected Runtime Exception: Throws undocumented NullPointerException on edge cases.
 *
 * <p>Used for Design Autopsy and verifying that Contract Tests catch defects.
 */
public class DefectivePaymentProcessor implements PaymentProcessor {
    private boolean sabotageNullReceipt = false;
    private boolean sabotageNullReference = false;
    private boolean sabotageSwallowZeroAmount = false;
    private boolean sabotageUnexpectedException = false;

    public void setSabotageNullReceipt(boolean flag) { this.sabotageNullReceipt = flag; }
    public void setSabotageNullReference(boolean flag) { this.sabotageNullReference = flag; }
    public void setSabotageSwallowZeroAmount(boolean flag) { this.sabotageSwallowZeroAmount = flag; }
    public void setSabotageUnexpectedException(boolean flag) { this.sabotageUnexpectedException = flag; }

    @Override
    public PaymentReceipt processPayment(PaymentRequest request) {
        // VIOLATION 1: Throws undocumented NullPointerException without precondition checking
        if (sabotageUnexpectedException) {
            String str = null;
            str.toLowerCase(); // Uncaught runtime error!
        }

        // VIOLATION 2: Silently swallows invalid amounts instead of throwing IllegalArgumentException
        if (request != null && request.amount() != null && request.amount().amountInCents() <= 0) {
            if (!sabotageSwallowZeroAmount) {
                // Should have thrown IllegalArgumentException per contract!
            }
        }

        // VIOLATION 3: Violates postcondition by returning null
        if (sabotageNullReceipt) {
            return null;
        }

        // VIOLATION 4: Violates postcondition by returning a receipt with a null transaction reference
        String ref = sabotageNullReference ? null : "SABOTEUR-TXN-999";

        // VIOLATION 5: Does not store receipt in any ledger (omits invariant maintenance)
        return new PaymentReceipt(
                request != null ? request.paymentId() : PaymentId.generate(),
                PaymentStatus.SUCCESS,
                ref,
                request != null ? request.amount() : Money.of(100, "INR"),
                Instant.now(),
                "Saboteur processed without validation"
        );
    }

    @Override
    public PaymentReceipt refundPayment(PaymentId paymentId, Money refundAmount) {
        // Violates contract: refunds arbitrary amounts without checking if original transaction existed
        return new PaymentReceipt(
                paymentId,
                PaymentStatus.REFUNDED,
                "SABOTEUR-REF-888",
                refundAmount,
                Instant.now(),
                "Blind refund processed"
        );
    }

    @Override
    public String getProcessorName() {
        return "DefectiveSaboteurProcessor";
    }

    @Override
    public boolean isProcessorAvailable() {
        return true;
    }

    @Override
    public Optional<PaymentReceipt> getProcessedTransaction(PaymentId paymentId) {
        // Violates postcondition: Even if processPayment returned SUCCESS, it is never found here!
        return Optional.empty();
    }
}
