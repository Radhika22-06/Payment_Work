package com.pixelbloom.payment.serviceimpl;

import com.pixelbloom.payment.dto.*;
import com.pixelbloom.payment.entity.GatewayPayment;
import com.pixelbloom.payment.entity.PaymentTransaction;
import com.pixelbloom.payment.repository.GatewayPaymentRepository;
import com.pixelbloom.payment.repository.PaymentTransactionRepository;
import com.pixelbloom.payment.service.PaymentService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private GatewayPaymentRepository gatewayPaymentRepository;
    
    @Autowired
    private PaymentTransactionRepository paymentTransactionRepository;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;
    
    @Value("${razorpay.signature.verify:true}")
    private boolean verifySignature;

    @Override
    public PaymentResponse createOrder(PaymentRequest request) {
        try {
            RazorpayClient razorpay = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
            
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", request.getAmount() * 100);
            orderRequest.put("currency", request.getCurrency());
            orderRequest.put("receipt", request.getReceipt() != null ? request.getReceipt() : "receipt_" + System.currentTimeMillis());

            Order order = razorpay.orders.create(orderRequest);
            String orderId = order.get("id");
            
            // Save to payment_transactions table
            PaymentTransaction transaction = new PaymentTransaction();
            transaction.setOrderId(orderId);
            transaction.setAmount(request.getAmount());
            transaction.setCurrency(request.getCurrency());
            transaction.setCustomerName(request.getCustomerName());
            transaction.setCustomerEmail(request.getCustomerEmail());
            transaction.setStatus(PaymentTransaction.PaymentStatus.PENDING);
            paymentTransactionRepository.save(transaction);
            
            return new PaymentResponse(true, "Order created successfully", 
                orderId, null, request.getAmount(), request.getCurrency(), 
                "created", null);
                
        } catch (RazorpayException e) {
            return new PaymentResponse(false, "Failed to create order: " + e.getMessage(), 
                null, null, null, null, null, null);
        }
    }

    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        try {
            String orderId = request.getRazorpayOrderId();
            String paymentId = request.getRazorpayPaymentId();
            String signature = request.getRazorpaySignature();
            
            // Conditional signature verification
            if (verifySignature) {
                String payload = orderId + "|" + paymentId;
                String expectedSignature = generateSignature(payload, razorpayKeySecret);
                
                if (!signature.equals(expectedSignature)) {
                    return new PaymentResponse(false, "Invalid signature", 
                        orderId, paymentId, null, null, "failed", null);
                }
            }
            
            // Update payment_transactions table
            PaymentTransaction existingTransaction = paymentTransactionRepository.findByOrderId(orderId).orElse(null);
            if (existingTransaction != null) {
                existingTransaction.setPaymentId(paymentId);
                existingTransaction.setSignature(signature);
                existingTransaction.setStatus(PaymentTransaction.PaymentStatus.COMPLETED);
                paymentTransactionRepository.save(existingTransaction);
            }
            
            // Save to gatewaypayments table
            GatewayPayment gatewayPayment = new GatewayPayment();
            gatewayPayment.setOrderId(orderId);
            gatewayPayment.setPaymentId(paymentId);
            gatewayPayment.setSignature(signature);
            gatewayPayment.setTransactionId(paymentId); // same as razorpayPaymentId
            gatewayPayment.setStatus("COMPLETED");
            gatewayPayment.setCustomerName(request.getCustomerName());
            gatewayPayment.setCustomerEmail(request.getCustomerEmail());
            gatewayPayment.setAmount(request.getAmount());
            gatewayPayment.setCurrency(request.getCurrency());
            gatewayPaymentRepository.save(gatewayPayment);
            
            return new PaymentResponse(true, "Payment processed successfully", 
                orderId, paymentId, request.getAmount(), request.getCurrency(), "completed", null);
                
        } catch (Exception e) {
            return new PaymentResponse(false, "Payment failed: " + e.getMessage(), 
                null, null, null, null, "failed", null);
        }
    }

    @Override
    public PaymentResponse verifyPayment(PaymentRequest request) {
        try {
            String orderId = request.getRazorpayOrderId();
            String paymentId = request.getRazorpayPaymentId();
            String signature = request.getRazorpaySignature();
            
            String payload = orderId + "|" + paymentId;
            String expectedSignature = generateSignature(payload, razorpayKeySecret);
            
            if (signature.equals(expectedSignature)) {
                return new PaymentResponse(true, "Payment verified successfully", 
                    orderId, paymentId, null, null, "verified", null);
            } else {
                return new PaymentResponse(false, "Invalid signature", 
                    orderId, paymentId, null, null, "failed", null);
            }
            
        } catch (Exception e) {
            return new PaymentResponse(false, "Verification failed: " + e.getMessage(), 
                null, null, null, null, "failed", null);
        }
    }
    
    private String generateSignature(String payload, String secret) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] hash = mac.doFinal(payload.getBytes());
        
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    @Override
    public PaymentResponse savePaymentDetails(PaymentRequest request) {
        return new PaymentResponse(false, "Method not implemented", null, null, null, null, null, null);
    }

    @Override
    public PaymentTransaction getOrderStatus(String orderId) {
        try {
            return paymentTransactionRepository.findByOrderId(orderId).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public RefundResponse refundPayment(RefundRequest request) {
        return new RefundResponse(false, "Method not implemented", null, null, null, null);
    }
}