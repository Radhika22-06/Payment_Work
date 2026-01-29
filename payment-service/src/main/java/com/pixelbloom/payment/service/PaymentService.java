package com.pixelbloom.payment.service;

import com.pixelbloom.payment.dto.*;
import com.pixelbloom.payment.entity.PaymentTransaction;

public interface PaymentService {
    
    PaymentResponse createOrder(PaymentRequest request);
    PaymentResponse processPayment(PaymentRequest request);
    PaymentResponse verifyPayment(PaymentRequest request);
    PaymentResponse savePaymentDetails(PaymentRequest request);
    PaymentTransaction getOrderStatus(String orderId);
    RefundResponse refundPayment(RefundRequest request);
}