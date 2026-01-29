package com.inventory.payment.repository;

import com.inventory.payment.entity.RefundTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface RefundTransactionRepository extends JpaRepository<RefundTransaction, Long> {
    
    Optional<RefundTransaction> findByRefundId(String refundId);
    Optional<RefundTransaction> findByPaymentId(String paymentId);
}