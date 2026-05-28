package com.besitosdenuez.heladeria.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.besitosdenuez.heladeria.entity.CardPayment;
import com.besitosdenuez.heladeria.entity.CashPayment;
import com.besitosdenuez.heladeria.entity.Customer;
import com.besitosdenuez.heladeria.entity.Employee;
import com.besitosdenuez.heladeria.entity.MenuItem;
import com.besitosdenuez.heladeria.entity.OrderItem;
import com.besitosdenuez.heladeria.entity.Payment;
import com.besitosdenuez.heladeria.entity.Store;
import com.besitosdenuez.heladeria.entity.Sundae;
import com.besitosdenuez.heladeria.entity.Ticket;
import com.besitosdenuez.heladeria.repository.CardPaymentRepository;
import com.besitosdenuez.heladeria.repository.CashPaymentRepository;
import com.besitosdenuez.heladeria.repository.CustomerRepository;
import com.besitosdenuez.heladeria.repository.EmployeeRepository;
import com.besitosdenuez.heladeria.repository.MenuItemRepository;
import com.besitosdenuez.heladeria.repository.OrderItemRepository;
import com.besitosdenuez.heladeria.repository.PaymentRepository;
import com.besitosdenuez.heladeria.repository.StoreRepository;
import com.besitosdenuez.heladeria.repository.SundaeRepository;
import com.besitosdenuez.heladeria.repository.TicketRepository;

import jakarta.persistence.EntityNotFoundException;

@RestController
@RequestMapping("/api/crud")
public class CrudApiController {
    private final StoreRepository stores;
    private final CustomerRepository customers;
    private final EmployeeRepository employees;
    private final PaymentRepository payments;
    private final CashPaymentRepository cashPayments;
    private final CardPaymentRepository cardPayments;
    private final MenuItemRepository menuItems;
    private final TicketRepository tickets;
    private final OrderItemRepository orderItems;
    private final SundaeRepository sundaes;

    public CrudApiController(
            StoreRepository stores,
            CustomerRepository customers,
            EmployeeRepository employees,
            PaymentRepository payments,
            CashPaymentRepository cashPayments,
            CardPaymentRepository cardPayments,
            MenuItemRepository menuItems,
            TicketRepository tickets,
            OrderItemRepository orderItems,
            SundaeRepository sundaes) {
        this.stores = stores;
        this.customers = customers;
        this.employees = employees;
        this.payments = payments;
        this.cashPayments = cashPayments;
        this.cardPayments = cardPayments;
        this.menuItems = menuItems;
        this.tickets = tickets;
        this.orderItems = orderItems;
        this.sundaes = sundaes;
    }

    @GetMapping("/stores")
    public List<Store> stores() {
        return stores.findAll();
    }

    @PostMapping("/stores")
    public Store createStore(@RequestBody Store store) {
        return stores.save(store);
    }

    @PutMapping("/stores/{id}")
    public Store updateStore(@PathVariable Long id, @RequestBody Store store) {
        require(stores.existsById(id), "No existe la tienda " + id);
        store.setStoreId(id);
        return stores.save(store);
    }

    @DeleteMapping("/stores/{id}")
    public void deleteStore(@PathVariable Long id) {
        stores.deleteById(id);
    }

    @GetMapping("/customers")
    public List<Customer> customers() {
        return customers.findAll();
    }

    @PostMapping("/customers")
    public Customer createCustomer(@RequestBody Customer customer) {
        return customers.save(customer);
    }

    @PutMapping("/customers/{id}")
    public Customer updateCustomer(@PathVariable Long id, @RequestBody Customer customer) {
        require(customers.existsById(id), "No existe el cliente " + id);
        customer.setCustomerId(id);
        return customers.save(customer);
    }

    @DeleteMapping("/customers/{id}")
    public void deleteCustomer(@PathVariable Long id) {
        customers.deleteById(id);
    }

    @GetMapping("/employees")
    public List<Employee> employees() {
        return employees.findAll();
    }

    @PostMapping("/employees")
    public Employee createEmployee(@RequestBody Employee employee) {
        return employees.save(employee);
    }

    @PutMapping("/employees/{id}")
    public Employee updateEmployee(@PathVariable Long id, @RequestBody Employee employee) {
        require(employees.existsById(id), "No existe el empleado " + id);
        employee.setEmployeeId(id);
        return employees.save(employee);
    }

    @DeleteMapping("/employees/{id}")
    public void deleteEmployee(@PathVariable Long id) {
        employees.deleteById(id);
    }

    @GetMapping("/payments")
    public List<Payment> payments() {
        return payments.findAll();
    }

    @PostMapping("/payments")
    public Payment createPayment(@RequestBody Payment payment) {
        return payments.save(payment);
    }

    @PutMapping("/payments/{id}")
    public Payment updatePayment(@PathVariable Long id, @RequestBody Payment payment) {
        require(payments.existsById(id), "No existe el pago " + id);
        payment.setPaymentId(id);
        return payments.save(payment);
    }

    @DeleteMapping("/payments/{id}")
    public void deletePayment(@PathVariable Long id) {
        cashPayments.findById(id).ifPresent(cashPayments::delete);
        cardPayments.findById(id).ifPresent(cardPayments::delete);
        payments.findById(id).ifPresent(payments::delete);
    }

    @GetMapping("/cash")
    public List<CashPayment> cash() {
        return cashPayments.findAll();
    }

    @PostMapping("/cash")
    public CashPayment createCash(@RequestBody CashPayment cashPayment) {
        return cashPayments.save(cashPayment);
    }

    @PutMapping("/cash/{id}")
    public CashPayment updateCash(@PathVariable Long id, @RequestBody CashPayment cashPayment) {
        require(cashPayments.existsById(id), "No existe el pago en efectivo " + id);
        cashPayment.setPaymentId(id);
        return cashPayments.save(cashPayment);
    }

    @DeleteMapping("/cash/{id}")
    public void deleteCash(@PathVariable Long id) {
        cashPayments.deleteById(id);
    }

    @GetMapping("/cards")
    public List<CardPayment> cards() {
        return cardPayments.findAll();
    }

    @PostMapping("/cards")
    public CardPayment createCard(@RequestBody CardPayment cardPayment) {
        return cardPayments.save(cardPayment);
    }

    @PutMapping("/cards/{id}")
    public CardPayment updateCard(@PathVariable Long id, @RequestBody CardPayment cardPayment) {
        require(cardPayments.existsById(id), "No existe el pago con tarjeta " + id);
        cardPayment.setPaymentId(id);
        return cardPayments.save(cardPayment);
    }

    @DeleteMapping("/cards/{id}")
    public void deleteCard(@PathVariable Long id) {
        cardPayments.deleteById(id);
    }

    @GetMapping("/menu-items")
    public List<MenuItem> menuItems() {
        return menuItems.findAll();
    }

    @PostMapping("/menu-items")
    public MenuItem createMenuItem(@RequestBody MenuItem menuItem) {
        return menuItems.save(menuItem);
    }

    @PutMapping("/menu-items/{id}")
    public MenuItem updateMenuItem(@PathVariable Long id, @RequestBody MenuItem menuItem) {
        require(menuItems.existsById(id), "No existe el producto " + id);
        menuItem.setMenuItemId(id);
        return menuItems.save(menuItem);
    }

    @DeleteMapping("/menu-items/{id}")
    public void deleteMenuItem(@PathVariable Long id) {
        menuItems.deleteById(id);
    }

    @GetMapping("/tickets")
    public List<Ticket> rawTickets() {
        return tickets.findAll();
    }

    @PostMapping("/tickets")
    public Ticket createTicket(@RequestBody Ticket ticket) {
        return tickets.save(ticket);
    }

    @PutMapping("/tickets/{id}")
    public Ticket updateTicket(@PathVariable Long id, @RequestBody Ticket ticket) {
        require(tickets.existsById(id), "No existe el ticket " + id);
        ticket.setTicketId(id);
        return tickets.save(ticket);
    }

    @DeleteMapping("/tickets/{id}")
    public void deleteRawTicket(@PathVariable Long id) {
        orderItems.deleteByTicketId(id);
        tickets.deleteById(id);
    }

    @GetMapping("/order-items")
    public List<OrderItem> orderItems() {
        return orderItems.findAll();
    }

    @PostMapping("/order-items")
    public OrderItem createOrderItem(@RequestBody OrderItem orderItem) {
        return orderItems.save(orderItem);
    }

    @PutMapping("/order-items/{id}")
    public OrderItem updateOrderItem(@PathVariable Long id, @RequestBody OrderItem orderItem) {
        require(orderItems.existsById(id), "No existe el detalle " + id);
        orderItem.setOrderItemId(id);
        return orderItems.save(orderItem);
    }

    @DeleteMapping("/order-items/{id}")
    public void deleteOrderItem(@PathVariable Long id) {
        orderItems.deleteById(id);
    }

    @GetMapping("/sundaes")
    public List<Sundae> sundaes() {
        return sundaes.findAll();
    }

    @PostMapping("/sundaes")
    public Sundae createSundae(@RequestBody Sundae sundae) {
        return sundaes.save(sundae);
    }

    @PutMapping("/sundaes/{id}")
    public Sundae updateSundae(@PathVariable Long id, @RequestBody Sundae sundae) {
        require(sundaes.existsById(id), "No existe el sundae " + id);
        sundae.setCustomId(id);
        return sundaes.save(sundae);
    }

    @DeleteMapping("/sundaes/{id}")
    public void deleteSundae(@PathVariable Long id) {
        sundaes.deleteById(id);
    }

    private void require(boolean condition, String message) {
        if (!condition) {
            throw new EntityNotFoundException(message);
        }
    }
}
