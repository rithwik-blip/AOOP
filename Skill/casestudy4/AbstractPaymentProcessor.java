package casestudy4;

import java.time.Instant;
import java.util.*;

/**
 * Skeletal base class enforcing common contract preconditions, postconditions,
 * transaction indexing, and class invariants for all payment processors.
 */
public abstract class AbstractPaymentProcessor implements PaymentProcessor {
    private final String processorName;
    protected final Map<PaymentId, PaymentReceipt> transactionStore = new HashMap<>();
    protected boolean available = true;

    protected AbstractPaymentProcessor(String processorName) {
        this.processorName = Objects.requireNonNull(processorName, "Processor name cannot be null");
    }

    @Override
    public final PaymentReceipt processPayment(PaymentRequest request) {
        // --- PRECONDITIONS CHECK ---
        assertPrecondition(request != null, "Precondition violated: PaymentRequest must not be null (Caller responsibility)");
        assertPrecondition(request.amount() != null && request.amount().amountInCents() > 0,
                "Precondition violated: Payment amount must be > 0 (Caller responsibility)");
        assertPrecondition(request.account() != null,
                "Precondition violated: PaymentAccount must not be null (Caller responsibility)");
        assertPrecondition(isProcessorAvailable(),
                "Precondition violated: Processor is currently offline or suspended (Caller responsibility)");

        // Idempotency: If already processed, return existing receipt
        if (transactionStore.containsKey(request.paymentId())) {
            return transactionStore.get(request.paymentId());
        }

        // Implementation hook
        PaymentReceipt receipt = executeGatewayPayment(request);

        // --- POSTCONDITIONS CHECK ---
        assertPostcondition(receipt != null,
                "Postcondition violated: Processor returned null receipt (Implementer bug)");
        assertPostcondition(receipt.paymentId().equals(request.paymentId()),
                "Postcondition violated: Receipt PaymentId does not match request (Implementer bug)");
        assertPostcondition(receipt.status() != null,
                "Postcondition violated: Receipt status must not be null (Implementer bug)");
        assertPostcondition(receipt.transactionReference() != null && !receipt.transactionReference().isBlank(),
                "Postcondition violated: Transaction reference must not be blank (Implementer bug)");

        // Record in internal ledger
        transactionStore.put(request.paymentId(), receipt);

        // --- INVARIANT CHECK ---
        checkClassInvariants();

        return receipt;
    }

    @Override
    public final PaymentReceipt refundPayment(PaymentId paymentId, Money refundAmount) {
        // --- PRECONDITIONS CHECK ---
        assertPrecondition(paymentId != null,
                "Precondition violated: PaymentId for refund must not be null");
        assertPrecondition(refundAmount != null && refundAmount.amountInCents() > 0,
                "Precondition violated: Refund amount must be > 0");
        assertPrecondition(transactionStore.containsKey(paymentId),
                "Precondition violated: Original transaction does not exist in store");

        PaymentReceipt original = transactionStore.get(paymentId);
        assertPrecondition(original.isSuccessful(),
                "Precondition violated: Cannot refund an unsuccessful transaction");
        assertPrecondition(refundAmount.amountInCents() <= original.amount().amountInCents(),
                "Precondition violated: Refund amount (" + refundAmount + ") exceeds original charge (" + original.amount() + ")");

        PaymentReceipt refundReceipt = executeGatewayRefund(original, refundAmount);

        // --- POSTCONDITIONS CHECK ---
        assertPostcondition(refundReceipt != null, "Postcondition: Refund receipt cannot be null");
        assertPostcondition(refundReceipt.status() == PaymentStatus.REFUNDED,
                "Postcondition: Refund receipt status must be REFUNDED");

        transactionStore.put(paymentId, refundReceipt);
        checkClassInvariants();
        return refundReceipt;
    }

    @Override
    public String getProcessorName() {
        return processorName;
    }

    @Override
    public boolean isProcessorAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public Optional<PaymentReceipt> getProcessedTransaction(PaymentId paymentId) {
        return Optional.ofNullable(transactionStore.get(paymentId));
    }

    /**
     * Gateway-specific execution logic implemented by subclasses.
     */
    protected abstract PaymentReceipt executeGatewayPayment(PaymentRequest request);

    /**
     * Gateway-specific refund logic implemented by subclasses.
     */
    protected abstract PaymentReceipt executeGatewayRefund(PaymentReceipt original, Money refundAmount);

    protected void assertPrecondition(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    protected void assertPostcondition(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }

    protected void checkClassInvariants() {
        // Class Invariant: Every stored transaction must have non-null reference and positive amount
        for (Map.Entry<PaymentId, PaymentReceipt> entry : transactionStore.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null) {
                throw new IllegalStateException("Class Invariant violated: Null key or value in transaction store");
            }
            if (entry.getValue().amount().amountInCents() <= 0) {
                throw new IllegalStateException("Class Invariant violated: Stored receipt has non-positive amount");
            }
        }
    }
}
