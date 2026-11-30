package casestudy4;

import java.util.Optional;

/**
 * PaymentProcessor Contract Interface.
 *
 * <p>Formal Design by Contract Specification:
 * <ul>
 *   <li><b>Method processPayment(PaymentRequest request):</b>
 *     <ul>
 *       <li><b>Preconditions:</b>
 *         <ul>
 *           <li>{@code request != null}</li>
 *           <li>{@code request.amount().amountInCents() > 0}</li>
 *           <li>{@code request.account() != null}</li>
 *           <li>{@code isProcessorAvailable() == true}</li>
 *         </ul>
 *       </li>
 *       <li><b>Postconditions:</b>
 *         <ul>
 *           <li>{@code result != null}</li>
 *           <li>{@code result.paymentId().equals(request.paymentId())}</li>
 *           <li>{@code result.status() != null} (either SUCCESS or FAILED)</li>
 *           <li>{@code result.transactionReference() != null && !result.transactionReference().isBlank()}</li>
 *           <li>If SUCCESS, {@code getProcessedTransaction(request.paymentId()).isPresent()}</li>
 *         </ul>
 *       </li>
 *     </ul>
 *   </li>
 *   <li><b>Method refundPayment(PaymentId paymentId, Money refundAmount):</b>
 *     <ul>
 *       <li><b>Preconditions:</b>
 *         <ul>
 *           <li>{@code paymentId != null}</li>
 *           <li>{@code refundAmount != null && refundAmount.amountInCents() > 0}</li>
 *           <li>The original transaction must exist and have status == SUCCESS</li>
 *           <li>{@code refundAmount.amountInCents() <= originalTransactionAmount}</li>
 *         </ul>
 *       </li>
 *       <li><b>Postconditions:</b>
 *         <ul>
 *           <li>{@code result != null}</li>
 *           <li>{@code result.status() == PaymentStatus.REFUNDED}</li>
 *         </ul>
 *       </li>
 *     </ul>
 *   </li>
 *   <li><b>Class Invariants:</b>
 *     <ul>
 *       <li>Non-negative ledger balance (processed totals >= refund totals).</li>
 *       <li>Idempotency: Processing the same PaymentId twice must either return the identical receipt
 *           or throw a designated duplicate exception without duplicate billing.</li>
 *       <li>No dangling or contradictory transaction state permitted.</li>
 *     </ul>
 *   </li>
 * </ul>
 */
public interface PaymentProcessor {

    /**
     * Executes a payment transaction following the defined contract.
     *
     * @param request the payment request specification; must not be null
     * @return a non-null PaymentReceipt indicating transaction outcome
     * @throws IllegalArgumentException if caller violates preconditions
     * @throws IllegalStateException if processor is unavailable or contract invariants breached
     */
    PaymentReceipt processPayment(PaymentRequest request);

    /**
     * Executes a refund for a previously settled successful transaction.
     *
     * @param paymentId the payment ID of the original successful transaction
     * @param refundAmount the amount to refund (must be <= original amount)
     * @return a non-null PaymentReceipt with status REFUNDED
     * @throws IllegalArgumentException if arguments violate preconditions
     * @throws IllegalStateException if transaction cannot be refunded
     */
    PaymentReceipt refundPayment(PaymentId paymentId, Money refundAmount);

    /**
     * Returns the name of the payment gateway / implementation type.
     *
     * @return implementation name string
     */
    String getProcessorName();

    /**
     * Checks if the processor is active and operational.
     *
     * @return true if available to accept transactions
     */
    boolean isProcessorAvailable();

    /**
     * Retrieves a previously processed transaction receipt if present.
     *
     * @param paymentId the payment ID to look up
     * @return Optional containing PaymentReceipt if found
     */
    Optional<PaymentReceipt> getProcessedTransaction(PaymentId paymentId);
}
