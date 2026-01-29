# Razorpay Payment API Documentation

## Create Order API

**Endpoint:** `POST /api/payment/create-order`

This API handles the complete Razorpay payment flow:

### Flow 1: Create Order Only
When called without payment details, it creates a Razorpay order and saves to `payment_transactions` table.

**Request Body:**
```json
{
    "amount": 100.0,
    "currency": "INR",
    "customerName": "John Doe",
    "customerEmail": "john@example.com"
}
```

**Response:**
```json
{
    "success": true,
    "message": "Order created successfully",
    "orderId": "order_razorpay_id",
    "amount": 100.0,
    "currency": "INR",
    "status": "created"
}
```

### Flow 2: Complete Payment Flow
When called with payment details, it:
1. Creates Razorpay order
2. Saves order_id, amount, currency, customer_name, customer_email to `payment_transactions` table
3. Verifies Razorpay signature
4. Saves order_id, payment_id, signature, transaction_id (same as razorpayPaymentId), status = COMPLETED, customer_name, customer_email to `gatewaypayments` table

**Request Body:**
```json
{
    "amount": 100.0,
    "currency": "INR",
    "customerName": "John Doe",
    "customerEmail": "john@example.com",
    "razorpayPaymentId": "pay_razorpay_payment_id",
    "razorpaySignature": "signature_from_razorpay"
}
```

**Response:**
```json
{
    "success": true,
    "message": "Payment processed successfully",
    "orderId": "order_razorpay_id",
    "paymentId": "pay_razorpay_payment_id",
    "amount": 100.0,
    "currency": "INR",
    "status": "completed"
}
```

## Database Tables

### payment_transactions
- id (Primary Key)
- order_id
- payment_id
- signature
- amount
- currency
- customer_name
- customer_email
- status (PENDING, COMPLETED, FAILED, REFUNDED)
- created_at
- updated_at

### gatewaypayments
- id (Primary Key)
- order_id
- payment_id
- signature
- transaction_id (same as razorpayPaymentId)
- amount
- currency
- customer_name
- customer_email
- status (COMPLETED)
- created_at

## Error Handling
- Invalid signature returns error response
- Missing required fields return validation errors
- Razorpay API errors are handled and returned as error responses