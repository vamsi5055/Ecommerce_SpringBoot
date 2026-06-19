package com.example.ecommerce.service;

import com.example.ecommerce.dto.PaymentRequest;
import com.example.ecommerce.dto.PaymentResponse;
import com.example.ecommerce.model.PaymentMode;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class PaymentService {
    /**
     * Simulate a payment gateway. Perform minimal validation and return success/failure.
     * This is intentionally simple — replace with a real gateway integration later.
     */
    public PaymentResponse processPayment(PaymentRequest request) {
        if (request == null) {
            return new PaymentResponse(false, "Invalid payment request.");
        }

        if (request.getPaymentMode() == null || request.getAmount() == null) {
            return new PaymentResponse(false, "Missing payment mode or amount.");
        }

        // Only ONLINE payments are processed here; other modes should not call this service.
        if (request.getPaymentMode() != PaymentMode.ONLINE) {
            return new PaymentResponse(false, "Payment mode not supported for online processing.");
        }

        String info = request.getPaymentInfo();
        if (info == null || info.trim().isEmpty()) {
            return new PaymentResponse(false, "Missing payment information (card/UPI/token).");
        }

        // Very basic heuristics: numeric length >= 12 -> treat as card; contains '@' treat as UPI
        String trimmed = info.trim();
        if (trimmed.contains("@")) {
            // UPI id basic validation
            if (!trimmed.contains("@")) {
                return new PaymentResponse(false, "Invalid UPI id.");
            }
        } else if (trimmed.matches("\\\\d{10,}") || trimmed.length() >= 12) {
            // card-like (not real validation)
        }

        // For simulation we accept the payment if above checks pass
        return new PaymentResponse(true, "Payment processed successfully (simulated).");
    }
}

