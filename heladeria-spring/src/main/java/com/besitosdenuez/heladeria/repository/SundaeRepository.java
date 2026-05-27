package com.besitosdenuez.heladeria.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.besitosdenuez.heladeria.entity.Sundae;

public interface SundaeRepository extends JpaRepository<Sundae, Long> {
    List<Sundae> findByMenuItemIdOrderByCustomIdAsc(Long menuItemId);
}
