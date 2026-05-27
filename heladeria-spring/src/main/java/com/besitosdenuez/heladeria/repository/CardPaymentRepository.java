package com.besitosdenuez.heladeria.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.besitosdenuez.heladeria.entity.CardPayment;

public interface CardPaymentRepository extends JpaRepository<CardPayment, Long> {
}
