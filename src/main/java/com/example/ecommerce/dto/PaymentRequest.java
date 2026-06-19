package com.example.ecommerce.dto;

import com.example.ecommerce.model.PaymentMode;

import java.math.BigDecimal;

public class PaymentRequest {
    private Long orderId;
    private PaymentMode paymentMode;
    private BigDecimal amount;
    // generic payment info: could be card number / upi id / token
    private String paymentInfo;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public PaymentMode getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(PaymentMode paymentMode) {
        this.paymentMode = paymentMode;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getPaymentInfo() {
        return paymentInfo;
    }

    public void setPaymentInfo(String paymentInfo) {
        this.paymentInfo = paymentInfo;
    }
}

