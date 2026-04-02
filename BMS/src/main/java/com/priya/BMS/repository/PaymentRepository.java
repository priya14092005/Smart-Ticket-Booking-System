package com.priya.BMS.repository;

import com.priya.BMS.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment,Long>
{
//    Optional<Payment> findByTransactionId(String transactionId);
Optional<Payment> findByTransactionalId(String transactionalId);
}
