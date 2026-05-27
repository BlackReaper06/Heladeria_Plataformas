package com.besitosdenuez.heladeria.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.besitosdenuez.heladeria.entity.Store;

public interface StoreRepository extends JpaRepository<Store, Long> {
}
