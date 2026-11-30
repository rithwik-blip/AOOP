package casestudy4;

import java.util.List;

/**
 * Main Demo Driver for Case Study 4:
 * 1. Demonstrates Credit Card, UPI, and Net Banking Payment Processors executing compliant transactions.
 * 2. Runs the universal contract-testing suite against each implementation.
 * 3. Injects the Defective Saboteur Processor to demonstrate detection of contract violations.
 * 4. Outputs comprehensive diagnostic tracing.
 */
public class CaseStudy4Demo {
    public static void main(String[] args) {
        System.out.println("===============================================================================");
        System.out.println("  CASE STUDY 4: E-COMMERCE ORDER PROCESSING SYSTEM");
        System.out.println("  Topic: Contract Testing, Design by Contract (DbC), and System Debugging");
        System.out.println("  Course: Advanced Object-Oriented Programming (AOOP)");
        System.out.println("===============================================================================\n");

        // 1. Instantiate Compliant Implementations
        PaymentProcessor creditCardProcessor = new CreditCardPaymentProcessor();
        PaymentProcessor upiProcessor = new UpiPaymentProcessor();
        PaymentProcessor netBankingProcessor = new NetBankingPaymentProcessor();

        List<PaymentProcessor> compliantProcessors = List.of(
                creditCardProcessor,
                upiProcessor,
                netBankingProcessor
        );

        // 2. Execute Universal Contract Test Suite Across All Processors
        System.out.println("-------------------------------------------------------------------------------");
        System.out.println(" PHASE 1: EVALUATING COMPLIANT PROCESSORS AGAINST SHARED CONTRACT TEST SUITE");
        System.out.println("-------------------------------------------------------------------------------");
        for (PaymentProcessor processor : compliantProcessors) {
            PaymentProcessorContractTester tester = new PaymentProcessorContractTester(processor);
            tester.runAllContractTests();
        }

        // 3. Demonstrate Payment Workflows in Action
        System.out.println("-------------------------------------------------------------------------------");
        System.out.println(" PHASE 2: REAL-WORLD E-COMMERCE CHECKOUT SIMULATION");
        System.out.println("-------------------------------------------------------------------------------");

        // Scenario A: Credit Card Payment
        PaymentRequest ccOrder = PaymentRequest.of(
                CustomerId.of("CUST-ALICE-1"),
                Money.inRupees(4999.00),
                PaymentAccount.forCreditCard("5424000011112222"),
                "ORDER-2026-CC-881"
        );
        PaymentReceipt ccReceipt = creditCardProcessor.processPayment(ccOrder);
        System.out.println("[Credit Card] Order processed:");
        System.out.println("  -> PaymentId: " + ccReceipt.paymentId());
        System.out.println("  -> Status:    " + ccReceipt.status());
        System.out.println("  -> Auth Ref:  " + ccReceipt.transactionReference());
        System.out.println("  -> Ledger Lookup Confirmed: " + creditCardProcessor.getProcessedTransaction(ccOrder.paymentId()).isPresent());

        // Scenario B: UPI Instant Transfer
        PaymentRequest upiOrder = PaymentRequest.of(
                CustomerId.of("CUST-BOB-2"),
                Money.inRupees(1250.50),
                PaymentAccount.forUPI("bob@oksbi"),
                "ORDER-2026-UPI-992"
        );
        PaymentReceipt upiReceipt = upiProcessor.processPayment(upiOrder);
        System.out.println("\n[UPI Gateway] Order processed:");
        System.out.println("  -> PaymentId: " + upiReceipt.paymentId());
        System.out.println("  -> Status:    " + upiReceipt.status());
        System.out.println("  -> RRN Ref:   " + upiReceipt.transactionReference());

        // Scenario C: Net Banking Portal
        PaymentRequest nbOrder = PaymentRequest.of(
                CustomerId.of("CUST-CHARLIE-3"),
                Money.inRupees(25000.00),
                PaymentAccount.forNetBanking("ICICI", "RET-9908821"),
                "ORDER-2026-NB-334"
        );
        PaymentReceipt nbReceipt = netBankingProcessor.processPayment(nbOrder);
        System.out.println("\n[Net Banking] Order processed:");
        System.out.println("  -> PaymentId: " + nbReceipt.paymentId());
        System.out.println("  -> Status:    " + nbReceipt.status());
        System.out.println("  -> CBS Ref:   " + nbReceipt.transactionReference());

        // 4. Saboteur / Defective Implementation Autopsy
        System.out.println("\n-------------------------------------------------------------------------------");
        System.out.println(" PHASE 3: DESIGN AUTOPSY & SABOTEUR CONTRACT VIOLATION DETECTION");
        System.out.println("-------------------------------------------------------------------------------");
        DefectivePaymentProcessor saboteur = new DefectivePaymentProcessor();

        // Test 1: Detecting Postcondition Breach (Null receipt)
        System.out.println("Case A: Injecting null receipt violation into Saboteur...");
        saboteur.setSabotageNullReceipt(true);
        try {
            PaymentProcessorContractTester saboteurTester = new PaymentProcessorContractTester(saboteur);
            saboteurTester.testValidPaymentProducesCompliantReceipt();
            System.err.println("  [FAIL] Test suite failed to detect null receipt!");
        } catch (AssertionError ex) {
            System.out.println("  [CAUGHT BY CONTRACT TEST] " + ex.getMessage());
        }

        // Test 2: Detecting Postcondition Breach (Missing Ledger Registration)
        System.out.println("\nCase B: Injecting ledger store omission (unrecorded transaction)...");
        saboteur.setSabotageNullReceipt(false);
        try {
            PaymentProcessorContractTester saboteurTester = new PaymentProcessorContractTester(saboteur);
            saboteurTester.testValidPaymentProducesCompliantReceipt();
            System.err.println("  [FAIL] Test suite failed to detect ledger omission!");
        } catch (AssertionError ex) {
            System.out.println("  [CAUGHT BY CONTRACT TEST] " + ex.getMessage());
        }

        // Test 3: Detecting Unexpected Runtime Exception (NPE)
        System.out.println("\nCase C: Injecting unexpected NullPointerException into processor...");
        saboteur.setSabotageUnexpectedException(true);
        try {
            PaymentProcessorContractTester saboteurTester = new PaymentProcessorContractTester(saboteur);
            saboteurTester.testNullRequestPreconditionRejection();
        } catch (AssertionError ex) {
            System.out.println("  [CAUGHT BY CONTRACT TEST] " + ex.getMessage());
        }

        System.out.println("\n===============================================================================");
        System.out.println("  CASE STUDY 4 EXECUTION & CONTRACT VERIFICATION COMPLETED SUCCESSFULLY!");
        System.out.println("===============================================================================");
    }
}
