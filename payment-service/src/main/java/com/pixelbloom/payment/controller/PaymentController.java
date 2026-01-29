package com.pixelbloom.payment.controller;

import com.pixelbloom.payment.dto.*;
import com.pixelbloom.payment.entity.PaymentTransaction;
import com.pixelbloom.payment.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173", "file://", "*"})
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/payment/create-order")
    public ResponseEntity<PaymentResponse> createRazorpayOrder(@Valid @RequestBody CreateOrderRequest request) {
        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setAmount(request.getAmount());
        paymentRequest.setCurrency(request.getCurrency());
        paymentRequest.setCustomerName(request.getCustomerName());
        paymentRequest.setCustomerEmail(request.getCustomerEmail());
        paymentRequest.setReceipt(request.getReceipt());
        paymentRequest.setRazorpayOrderId(request.getRazorpayOrderId());
        paymentRequest.setRazorpayPaymentId(request.getRazorpayPaymentId());
        paymentRequest.setRazorpaySignature(request.getRazorpaySignature());
        
        // If payment details are provided, complete the full flow
        if (request.getRazorpayPaymentId() != null && request.getRazorpaySignature() != null) {
            // Create order first
            PaymentResponse createResponse = paymentService.createOrder(paymentRequest);
            if (!createResponse.isSuccess()) {
                return ResponseEntity.badRequest().body(createResponse);
            }
            
            // Set the order ID and process payment
            paymentRequest.setRazorpayOrderId(createResponse.getOrderId());
            PaymentResponse processResponse = paymentService.processPayment(paymentRequest);
            return processResponse.isSuccess() ? ResponseEntity.ok(processResponse) : ResponseEntity.badRequest().body(processResponse);
        } else {
            // Just create the order
            PaymentResponse response = paymentService.createOrder(paymentRequest);
            return response.isSuccess() ? ResponseEntity.ok(response) : ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/payment/process")
    public ResponseEntity<PaymentResponse> processPayment(@RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.processPayment(request);
        return response.isSuccess() ? ResponseEntity.ok(response) : ResponseEntity.badRequest().body(response);
    }

    @PostMapping("/payment/verify")
    public ResponseEntity<PaymentResponse> verifyPayment(@RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.verifyPayment(request);
        return response.isSuccess() ? ResponseEntity.ok(response) : ResponseEntity.badRequest().body(response);
    }

    @PostMapping("/payment/details")
    public ResponseEntity<PaymentResponse> savePaymentDetails(@RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.savePaymentDetails(request);
        return response.isSuccess() ? ResponseEntity.ok(response) : ResponseEntity.badRequest().body(response);
    }

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<?> getOrderStatus(@PathVariable String orderId) {
        PaymentTransaction payment = paymentService.getOrderStatus(orderId);
        if (payment != null) {
            return ResponseEntity.ok(payment);
        } else {
            return ResponseEntity.ok(Map.of(
                "success", false,
                "message", "Order not found",
                "orderId", orderId
            ));
        }
    }

    @PostMapping("/payment/refund")
    public ResponseEntity<RefundResponse> refundPayment(@Valid @RequestBody RefundRequest request) {
        RefundResponse response = paymentService.refundPayment(request);
        return response.isSuccess() ? ResponseEntity.ok(response) : ResponseEntity.badRequest().body(response);
    }
}