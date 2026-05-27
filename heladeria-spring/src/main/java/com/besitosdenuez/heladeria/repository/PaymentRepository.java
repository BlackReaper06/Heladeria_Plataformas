package com.besitosdenuez.heladeria.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.besitosdenuez.heladeria.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
