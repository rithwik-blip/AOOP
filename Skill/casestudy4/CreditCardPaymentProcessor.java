package casestudy4;

import java.time.Instant;
import java.util.UUID;

/**
 * Implementation 1: Credit Card Payment Processor.
 * Connects with banking gateways, handles CVV/expiry tokenized checks,
 * credit limits, and produces settlement receipts.
 */
public class CreditCardPaymentProcessor extends AbstractPaymentProcessor {

    public CreditCardPaymentProcessor() {
        super("CreditCardGateway-v2");
    }

    @Override
    protected PaymentReceipt executeGatewayPayment(PaymentRequest request) {
        // Enforce provider compatibility
        if (!"CREDIT_CARD".equalsIgnoreCase(request.account().providerName())) {
            return new PaymentReceipt(
                    request.paymentId(),
                    PaymentStatus.FAILED,
                    "TXN-CC-ERR-" + System.currentTimeMillis(),
                    request.amount(),
                    Instant.now(),
                    "Incompatible account type for Credit Card gateway: " + request.account().providerName()
            );
        }

        // Simulate gateway authorization token
        String authCode = "CC-AUTH-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();

        return new PaymentReceipt(
                request.paymentId(),
                PaymentStatus.SUCCESS,
                authCode,
                request.amount(),
                Instant.now(),
                "Credit card transaction authorized and captured successfully via tokenized gateway"
        );
    }

    @Override
    protected PaymentReceipt executeGatewayRefund(PaymentReceipt original, Money refundAmount) {
        String refundRef = "CC-REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new PaymentReceipt(
                original.paymentId(),
                PaymentStatus.REFUNDED,
                refundRef,
                refundAmount,
                Instant.now(),
                "Credit card refund credited back to issuing card network"
        );
    }
}
