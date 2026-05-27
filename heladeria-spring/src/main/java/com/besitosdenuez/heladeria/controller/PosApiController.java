package com.besitosdenuez.heladeria.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.besitosdenuez.heladeria.dto.SaleRequest;
import com.besitosdenuez.heladeria.dto.TicketDto;
import com.besitosdenuez.heladeria.entity.Employee;
import com.besitosdenuez.heladeria.entity.MenuItem;
import com.besitosdenuez.heladeria.entity.Store;
import com.besitosdenuez.heladeria.entity.Sundae;
import com.besitosdenuez.heladeria.repository.EmployeeRepository;
import com.besitosdenuez.heladeria.repository.MenuItemRepository;
import com.besitosdenuez.heladeria.repository.StoreRepository;
import com.besitosdenuez.heladeria.repository.SundaeRepository;
import com.besitosdenuez.heladeria.service.SalesService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class PosApiController {
    private final SalesService salesService;
    private final EmployeeRepository employeeRepository;
    private final MenuItemRepository menuItemRepository;
    private final SundaeRepository sundaeRepository;
    private final StoreRepository storeRepository;

    public PosApiController(
            SalesService salesService,
            EmployeeRepository employeeRepository,
            MenuItemRepository menuItemRepository,
            SundaeRepository sundaeRepository,
            StoreRepository storeRepository) {
        this.salesService = salesService;
        this.employeeRepository = employeeRepository;
        this.menuItemRepository = menuItemRepository;
        this.sundaeRepository = sundaeRepository;
        this.storeRepository = storeRepository;
    }

    @GetMapping("/employees")
    public List<Employee> employees() {
        return employeeRepository.findAll();
    }

    @GetMapping("/menu")
    public List<MenuItem> menu() {
        return menuItemRepository.findAllByOrderByMenuItemIdAsc();
    }

    @GetMapping("/sundaes")
    public List<Sundae> sundaes(@RequestParam(required = false) Long menuItemId) {
        if (menuItemId == null) {
            return sundaeRepository.findAll();
        }
        return sundaeRepository.findByMenuItemIdOrderByCustomIdAsc(menuItemId);
    }

    @GetMapping("/stores/{id}")
    public Store store(@PathVariable Long id) {
        return storeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe la tienda " + id));
    }

    @PostMapping("/sales")
    public TicketDto sale(@Valid @RequestBody SaleRequest request) {
        return salesService.createSale(request);
    }

    @GetMapping("/tickets")
    public List<TicketDto> tickets() {
        return salesService.listTickets();
    }

    @DeleteMapping("/tickets/{id}")
    public void deleteTicket(@PathVariable Long id, @RequestParam Long managerId) {
        salesService.deleteTicket(id, managerId);
    }
}
