package com.besitosdenuez.heladeria.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.besitosdenuez.heladeria.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
