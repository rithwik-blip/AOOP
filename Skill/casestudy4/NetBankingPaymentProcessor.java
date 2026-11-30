package casestudy4;

import java.time.Instant;
import java.util.UUID;

/**
 * Implementation 3: Net Banking Payment Processor.
 * Connects to core banking systems (CBS), verifies corporate/retail bank portal status,
 * and issues authenticated gateway transaction receipts.
 */
public class NetBankingPaymentProcessor extends AbstractPaymentProcessor {

    public NetBankingPaymentProcessor() {
        super("CBS-NetBanking-Aggregator-v1");
    }

    @Override
    protected PaymentReceipt executeGatewayPayment(PaymentRequest request) {
        if (!"NET_BANKING".equalsIgnoreCase(request.account().providerName())) {
            return new PaymentReceipt(
                    request.paymentId(),
                    PaymentStatus.FAILED,
                    "TXN-NB-ERR-" + System.currentTimeMillis(),
                    request.amount(),
                    Instant.now(),
                    "Incompatible account type for Net Banking gateway: " + request.account().providerName()
            );
        }

        String cbsRef = "NB-CBS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        return new PaymentReceipt(
                request.paymentId(),
                PaymentStatus.SUCCESS,
                cbsRef,
                request.amount(),
                Instant.now(),
                "Net Banking transaction authenticated through core banking portal and settled"
        );
    }

    @Override
    protected PaymentReceipt executeGatewayRefund(PaymentReceipt original, Money refundAmount) {
        String nbRef = "NB-REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new PaymentReceipt(
                original.paymentId(),
                PaymentStatus.REFUNDED,
                nbRef,
                refundAmount,
                Instant.now(),
                "Net banking refund credited back to customer savings/current ledger account"
        );
    }
}
