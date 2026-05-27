package com.besitosdenuez.heladeria.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.besitosdenuez.heladeria.entity.MenuItem;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findAllByOrderByMenuItemIdAsc();
}
