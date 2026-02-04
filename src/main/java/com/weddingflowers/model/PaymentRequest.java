package com.weddingflowers.model;

import jakarta.validation.constraints.NotBlank;

public class PaymentRequest {
    @NotBlank(message = "Transaction ID is required")
    private String transactionId;

    public PaymentRequest() {
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
}
