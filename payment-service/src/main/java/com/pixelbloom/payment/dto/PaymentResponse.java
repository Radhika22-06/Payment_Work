package com.pixelbloom.payment.dto;

public class PaymentResponse {
    
    private boolean success;
    private String message;
    private String orderId;
    private String paymentId;
    private Double amount;
    private String currency;
    private String status;
    private Object order;
    
    public PaymentResponse() {}
    
    public PaymentResponse(boolean success, String message, String orderId, String paymentId, 
                          Double amount, String currency, String status, Object order) {
        this.success = success;
        this.message = message;
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.order = order;
    }
    
    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Object getOrder() { return order; }
    public void setOrder(Object order) { this.order = order; }
}