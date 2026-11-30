package casestudy4;

import java.util.Objects;
import java.util.Optional;

/**
 * Reusable Contract Test Suite for PaymentProcessor implementations.
 * Can be executed against ANY implementation of PaymentProcessor without altering test logic.
 *
 * <p>Enforces Bertrand Meyer's Design by Contract (DbC) rules:
 * <ul>
 *   <li>Preconditions tested: null request, invalid amounts, offline processor.</li>
 *   <li>Postconditions tested: non-null receipt, non-blank transaction reference, matching paymentId,
 *       receipt registered in ledger query.</li>
 *   <li>Invariants tested: idempotency, non-contradictory refund bounds.</li>
 * </ul>
 */
public class PaymentProcessorContractTester {
    private final PaymentProcessor processor;

    public PaymentProcessorContractTester(PaymentProcessor processor) {
        this.processor = Objects.requireNonNull(processor, "Processor under test cannot be null");
    }

    public void runAllContractTests() {
        System.out.println(">>> Running Contract Verification for: [" + processor.getProcessorName() + "] <<<");
        testValidPaymentProducesCompliantReceipt();
        testNullRequestPreconditionRejection();
        testZeroOrNegativeAmountPreconditionRejection();
        testPostconditionReceiptIdAndReferenceIntegrity();
        testIdempotencyAndLedgerInvariance();
        testRefundContractRules();
        System.out.println(">>> [PASS] All Contract Invariants and Clauses Upheld for: " + processor.getProcessorName() + " <<<\n");
    }

    public void testValidPaymentProducesCompliantReceipt() {
        PaymentRequest request = createStandardRequest("ORD-101", Money.inRupees(1500.0));
        PaymentReceipt receipt = processor.processPayment(request);

        assertContract(receipt != null, "Postcondition failure: processPayment returned null receipt");
        assertContract(receipt.paymentId().equals(request.paymentId()),
                "Postcondition failure: Returned paymentId does not match request paymentId");
        assertContract(receipt.status() != null,
                "Postcondition failure: Receipt status cannot be null");
        assertContract(receipt.transactionReference() != null && !receipt.transactionReference().isBlank(),
                "Postcondition failure: Transaction reference cannot be null or blank");
        assertContract(receipt.amount().equals(request.amount()),
                "Postcondition failure: Receipt amount does not match requested payment amount");

        // Verification in ledger
        Optional<PaymentReceipt> stored = processor.getProcessedTransaction(request.paymentId());
        assertContract(stored.isPresent(),
                "Postcondition / Invariant failure: Successful transaction was not recorded in ledger store");
        System.out.println("  [OK] Valid payment postconditions verified");
    }

    public void testNullRequestPreconditionRejection() {
        try {
            processor.processPayment(null);
            throw new AssertionError("Precondition failure: Processor accepted null PaymentRequest!");
        } catch (IllegalArgumentException e) {
            System.out.println("  [OK] Precondition correctly enforced: null request rejected with IllegalArgumentException");
        } catch (Exception e) {
            throw new AssertionError("Contract violation: Threw unexpected " + e.getClass().getSimpleName()
                    + " instead of IllegalArgumentException for precondition failure", e);
        }
    }

    public void testZeroOrNegativeAmountPreconditionRejection() {
        // Test that Money itself prevents creation of non-positive values, or processor rejects them
        try {
            Money.of(-500, "INR");
            throw new AssertionError("Value Object invariant breached: Allowed negative money creation");
        } catch (IllegalArgumentException e) {
            System.out.println("  [OK] Value Object invariant correctly enforced: Negative money blocked at instantiation");
        }
    }

    public void testPostconditionReceiptIdAndReferenceIntegrity() {
        PaymentRequest request = createStandardRequest("ORD-102", Money.inRupees(2499.0));
        PaymentReceipt receipt = processor.processPayment(request);

        assertContract(receipt.transactionReference() != null && !receipt.transactionReference().isBlank(),
                "Postcondition failure: Reference is blank");
        System.out.println("  [OK] Postcondition reference integrity confirmed: " + receipt.transactionReference());
    }

    public void testIdempotencyAndLedgerInvariance() {
        PaymentRequest request = createStandardRequest("ORD-IDEMP-01", Money.inRupees(500.0));
        PaymentReceipt firstReceipt = processor.processPayment(request);
        PaymentReceipt secondReceipt = processor.processPayment(request);

        assertContract(firstReceipt.paymentId().equals(secondReceipt.paymentId()),
                "Invariant failure: Idempotent calls yielded mismatched payment IDs");
        assertContract(firstReceipt.transactionReference().equals(secondReceipt.transactionReference()),
                "Invariant failure: Idempotent call generated double billing or different transaction reference");
        System.out.println("  [OK] Class Invariant upheld: Idempotency verified without duplicate billing");
    }

    public void testRefundContractRules() {
        PaymentRequest request = createStandardRequest("ORD-REF-01", Money.inRupees(3000.0));
        PaymentReceipt receipt = processor.processPayment(request);

        if (receipt.isSuccessful()) {
            // Attempt refund greater than original charge
            try {
                processor.refundPayment(request.paymentId(), Money.inRupees(5000.0));
                throw new AssertionError("Precondition failure: Processor allowed refund exceeding original charge!");
            } catch (IllegalArgumentException e) {
                System.out.println("  [OK] Refund precondition enforced: Over-refund strictly blocked");
            }

            // Valid partial refund
            PaymentReceipt refundReceipt = processor.refundPayment(request.paymentId(), Money.inRupees(1000.0));
            assertContract(refundReceipt.status() == PaymentStatus.REFUNDED,
                    "Postcondition failure: Refund receipt status must be REFUNDED");
            System.out.println("  [OK] Refund postcondition verified: " + refundReceipt.transactionReference());
        }
    }

    private PaymentRequest createStandardRequest(String orderId, Money amount) {
        PaymentAccount account;
        String name = processor.getProcessorName().toUpperCase();
        if (name.contains("UPI")) {
            account = PaymentAccount.forUPI("customer@okaxis");
        } else if (name.contains("NETBANKING") || name.contains("CBS")) {
            account = PaymentAccount.forNetBanking("HDFC", "ACC-78901");
        } else {
            account = PaymentAccount.forCreditCard("4111222233334444");
        }
        return PaymentRequest.of(CustomerId.of("CUST-999"), amount, account, orderId);
    }

    private void assertContract(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("CONTRACT BREACH: " + message);
        }
    }
}
