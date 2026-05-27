package com.besitosdenuez.heladeria.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.besitosdenuez.heladeria.entity.CashPayment;

public interface CashPaymentRepository extends JpaRepository<CashPayment, Long> {
}
