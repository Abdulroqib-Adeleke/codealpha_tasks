package task_3.src;

import java.util.Random;

/**
 * PaymentSimulator
 * ----------------
 * Simulates a payment gateway without contacting any real payment
 * processor. Performs basic card validation, "charges" the amount,
 * and produces a mock transaction ID. Occasionally simulates a decline
 * so the booking flow has to handle failure realistically.
 */
public class PaymentSimulator {

    private final Random random = new Random();

    public static class PaymentResult {
        public final boolean success;
        public final String transactionId;
        public final String message;

        PaymentResult(boolean success, String transactionId, String message) {
            this.success = success;
            this.transactionId = transactionId;
            this.message = message;
        }
    }

    /**
     * Simulate charging a card for the given amount.
     * Basic validation: card number must be 13-19 digits, CVV 3-4 digits.
     */
    public PaymentResult charge(String cardNumber, String cvv, double amount) {
        String digitsOnly = cardNumber == null ? "" : cardNumber.replaceAll("\\s|-", "");

        if (!digitsOnly.matches("\\d{13,19}")) {
            return new PaymentResult(false, null, "Invalid card number.");
        }
        if (cvv == null || !cvv.matches("\\d{3,4}")) {
            return new PaymentResult(false, null, "Invalid CVV.");
        }
        if (amount <= 0) {
            return new PaymentResult(false, null, "Invalid charge amount.");
        }

        // Simulate a small chance of a random decline, like a real gateway would.
        boolean declined = random.nextInt(20) == 0; // ~5% simulated decline rate
        if (declined) {
            return new PaymentResult(false, null, "Payment declined by issuing bank (simulated).");
        }

        String txnId = "TXN-" + System.currentTimeMillis() + "-" + (100 + random.nextInt(900));
        return new PaymentResult(true, txnId,
                String.format("Payment of $%.2f approved.", amount));
    }

    /** Simulate refunding a previously successful payment. */
    public PaymentResult refund(String originalTransactionId, double amount) {
        if (originalTransactionId == null) {
            return new PaymentResult(false, null, "No original transaction to refund.");
        }
        String refundId = "RFD-" + System.currentTimeMillis() + "-" + (100 + random.nextInt(900));
        return new PaymentResult(true, refundId,
                String.format("Refund of $%.2f processed for %s.", amount, originalTransactionId));
    }
}
