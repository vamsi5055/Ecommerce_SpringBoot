package com.example.ecommerce.controller;

import com.example.ecommerce.dto.PaymentRequest;
import com.example.ecommerce.dto.PaymentResponse;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.service.PaymentService;
import com.example.ecommerce.service.StoreService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class PaymentController {
    private final PaymentService paymentService;
    private final StoreService storeService;

    public PaymentController(PaymentService paymentService, StoreService storeService) {
        this.paymentService = paymentService;
        this.storeService = storeService;
    }

    @PostMapping("/pay")
    public ResponseEntity<?> pay(@Valid @RequestBody PaymentRequest request) {
        if (request.getOrderId() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "orderId is required."));
        }

        Order order = storeService.getOrders().stream()
                .filter(o -> o.getId().equals(request.getOrderId()))
                .findFirst()
                .orElse(null);

        if (order == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Order not found."));
        }

        // Basic amount sanity check
        if (request.getAmount() == null || request.getAmount().doubleValue() <= 0) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid amount."));
        }

        PaymentResponse result = paymentService.processPayment(request);
        if (!result.isSuccess()) {
            return ResponseEntity.badRequest().body(Map.of("message", result.getMessage()));
        }

        return ResponseEntity.ok(result);
    }
}

