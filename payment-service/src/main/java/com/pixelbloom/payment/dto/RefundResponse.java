package com.pixelbloom.payment.dto;

public class RefundResponse {
    
    private boolean success;
    private String message;
    private String refundId;
    private String paymentId;
    private Double amount;
    private String status;
    
    public RefundResponse() {}
    
    public RefundResponse(boolean success, String message, String refundId, 
                         String paymentId, Double amount, String status) {
        this.success = success;
        this.message = message;
        this.refundId = refundId;
        this.paymentId = paymentId;
        this.amount = amount;
        this.status = status;
    }
    
    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getRefundId() { return refundId; }
    public void setRefundId(String refundId) { this.refundId = refundId; }
    
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}