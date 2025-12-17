package com.retailapp.processor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
public class PaymentProcessor {

    /**
     * Process payment for an order.
     * This is a simulated payment processor.
     * In production, this would integrate with payment gateways like:
     * - Stripe
     * - Razorpay
     * - PayPal
     * 
     * @param paymentMethod The payment method (CREDIT_CARD, DEBIT_CARD, UPI, etc.)
     * @param amount The total amount to charge
     * @return Payment transaction ID
     */
    public String processPayment(String paymentMethod, BigDecimal amount) {
        log.info("Processing payment: method={}, amount={}", paymentMethod, amount);
        
        // Simulate payment processing delay
        simulateProcessingDelay();
        
        // Simulate validation
        validatePaymentMethod(paymentMethod);
        validateAmount(amount);
        
        // Generate mock transaction ID
        String transactionId = generateTransactionId();
        
        log.info("Payment processed successfully. Transaction ID: {}", transactionId);
        return transactionId;
    }

    /**
     * Refund a payment.
     */
    public boolean refundPayment(String transactionId, BigDecimal amount) {
        log.info("Processing refund for transaction {}: amount={}", transactionId, amount);
        
        // Simulate refund processing
        simulateProcessingDelay();
        
        log.info("Refund processed successfully for transaction: {}", transactionId);
        return true;
    }

    /**
     * Validate payment status.
     */
    public boolean validatePayment(String transactionId) {
        log.info("Validating payment: transactionId={}", transactionId);
        // In production, this would verify with the payment gateway
        return transactionId != null && transactionId.startsWith("TXN_");
    }

    private void validatePaymentMethod(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new IllegalArgumentException("Payment method is required");
        }
        
        // Supported payment methods
        String[] validMethods = {"CREDIT_CARD", "DEBIT_CARD", "UPI", "NET_BANKING", "COD", "WALLET"};
        boolean isValid = false;
        for (String method : validMethods) {
            if (method.equalsIgnoreCase(paymentMethod)) {
                isValid = true;
                break;
            }
        }
        
        if (!isValid) {
            log.warn("Unknown payment method: {}. Proceeding anyway...", paymentMethod);
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero");
        }
        
        // Max transaction limit simulation
        BigDecimal maxLimit = new BigDecimal("100000");
        if (amount.compareTo(maxLimit) > 0) {
            log.warn("Payment amount {} exceeds recommended limit {}", amount, maxLimit);
        }
    }

    private void simulateProcessingDelay() {
        try {
            // Simulate 100ms processing time
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private String generateTransactionId() {
        return "TXN_" + System.currentTimeMillis() + "_" + 
               String.format("%04d", (int) (Math.random() * 10000));
    }
}
