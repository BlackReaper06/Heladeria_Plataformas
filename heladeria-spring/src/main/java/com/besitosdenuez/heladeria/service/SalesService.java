package com.besitosdenuez.heladeria.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.camel.ProducerTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.besitosdenuez.heladeria.dto.CustomSundaeRequest;
import com.besitosdenuez.heladeria.dto.SaleItemRequest;
import com.besitosdenuez.heladeria.dto.SaleRequest;
import com.besitosdenuez.heladeria.dto.TicketDto;
import com.besitosdenuez.heladeria.dto.TicketProductDto;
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

@Service
public class SalesService {
    private final IdService idService;
    private final ProducerTemplate producerTemplate;
    private final EmployeeRepository employeeRepository;
    private final CustomerRepository customerRepository;
    private final MenuItemRepository menuItemRepository;
    private final PaymentRepository paymentRepository;
    private final CashPaymentRepository cashPaymentRepository;
    private final CardPaymentRepository cardPaymentRepository;
    private final TicketRepository ticketRepository;
    private final OrderItemRepository orderItemRepository;
    private final SundaeRepository sundaeRepository;
    private final StoreRepository storeRepository;

    public SalesService(
            IdService idService,
            ProducerTemplate producerTemplate,
            EmployeeRepository employeeRepository,
            CustomerRepository customerRepository,
            MenuItemRepository menuItemRepository,
            PaymentRepository paymentRepository,
            CashPaymentRepository cashPaymentRepository,
            CardPaymentRepository cardPaymentRepository,
            TicketRepository ticketRepository,
            OrderItemRepository orderItemRepository,
            SundaeRepository sundaeRepository,
            StoreRepository storeRepository) {
        this.idService = idService;
        this.producerTemplate = producerTemplate;
        this.employeeRepository = employeeRepository;
        this.customerRepository = customerRepository;
        this.menuItemRepository = menuItemRepository;
        this.paymentRepository = paymentRepository;
        this.cashPaymentRepository = cashPaymentRepository;
        this.cardPaymentRepository = cardPaymentRepository;
        this.ticketRepository = ticketRepository;
        this.orderItemRepository = orderItemRepository;
        this.sundaeRepository = sundaeRepository;
        this.storeRepository = storeRepository;
    }

    @Transactional
    public synchronized TicketDto createSale(SaleRequest request) {
        Employee employee = employeeRepository.findById(request.employeeId())
                .orElseThrow(() -> new EntityNotFoundException("No existe el empleado " + request.employeeId()));

        BigDecimal total = calculateTotal(request.items());
        if (total.signum() <= 0) {
            throw new IllegalArgumentException("La venta no tiene productos validos");
        }

        boolean cash = "CASH".equalsIgnoreCase(request.paymentMethod());
        if (cash && (request.received() == null || request.received().compareTo(total) < 0)) {
            throw new IllegalArgumentException("El pago en efectivo es menor al total");
        }

        Long customerId = idService.nextAvailableId("CUSTOMERS", "CustomerID", customerRepository::existsById);
        Long paymentId = idService.nextAvailableId("PAYMENT", "PaymentID", paymentRepository::existsById);
        Long ticketId = idService.nextAvailableId("TICKET", "TicketID", ticketRepository::existsById);

        Customer customer = new Customer();
        customer.setCustomerId(customerId);
        customer.setName(request.customerName().trim());
        customerRepository.save(customer);

        Payment payment = new Payment();
        payment.setPaymentId(paymentId);
        payment.setIsCash(cash ? 1 : 0);
        payment.setAmount(total);
        paymentRepository.save(payment);

        if (cash) {
            CashPayment cashPayment = new CashPayment();
            cashPayment.setPaymentId(paymentId);
            cashPayment.setReceived(request.received());
            cashPayment.setChangeAmount(request.received().subtract(total));
            cashPaymentRepository.save(cashPayment);
        } else {
            CardPayment cardPayment = new CardPayment();
            cardPayment.setPaymentId(paymentId);
            cardPayment.setCardNum(cardNumber(request.cardLast4()));
            cardPaymentRepository.save(cardPayment);
        }

        Ticket ticket = new Ticket();
        ticket.setTicketId(ticketId);
        ticket.setOrderDate(LocalDateTime.now());
        ticket.setStoreId(employee.getStoreId() != null ? employee.getStoreId() : 1L);
        ticket.setEmployeeId(employee.getEmployeeId());
        ticket.setCustomerId(customerId);
        ticket.setPaymentId(paymentId);
        ticketRepository.save(ticket);

        for (SaleItemRequest item : request.items()) {
            saveOrderItem(ticketId, item, request.comments());
        }

        TicketDto dto = buildTicketDto(ticket);
        producerTemplate.asyncSendBody("direct:venta-creada", event("venta.creada", dto.ticketId(), dto.total()));
        return dto;
    }

    @Transactional(readOnly = true)
    public List<TicketDto> listTickets() {
        return ticketRepository.findAllByOrderByTicketIdAsc().stream()
                .map(this::buildTicketDto)
                .toList();
    }

    @Transactional
    public void deleteTicket(Long ticketId, Long managerId) {
        Long realManagerId = employeeRepository.findManagerId();
        if (realManagerId == null) {
            throw new IllegalStateException("No se encontro un gerente en EMPLOYEE");
        }
        if (!realManagerId.equals(managerId)) {
            throw new IllegalArgumentException("ID de gerente incorrecto");
        }

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new EntityNotFoundException("No existe el ticket " + ticketId));
        Long paymentId = ticket.getPaymentId();

        orderItemRepository.deleteByTicketId(ticketId);
        ticketRepository.delete(ticket);
        if (paymentId != null) {
            cashPaymentRepository.findById(paymentId).ifPresent(cashPaymentRepository::delete);
            cardPaymentRepository.findById(paymentId).ifPresent(cardPaymentRepository::delete);
            paymentRepository.findById(paymentId).ifPresent(paymentRepository::delete);
        }

        producerTemplate.asyncSendBody("direct:ticket-eliminado", event("ticket.eliminado", ticketId, BigDecimal.ZERO));
    }

    private BigDecimal calculateTotal(List<SaleItemRequest> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (SaleItemRequest item : items) {
            MenuItem menuItem = menuItemRepository.findById(item.menuItemId())
                    .orElseThrow(() -> new EntityNotFoundException("No existe el producto " + item.menuItemId()));
            total = total.add(menuItem.getPrice().multiply(BigDecimal.valueOf(item.quantity())));
        }
        return total;
    }

    private void saveOrderItem(Long ticketId, SaleItemRequest item, String generalComments) {
        MenuItem menuItem = menuItemRepository.findById(item.menuItemId())
                .orElseThrow(() -> new EntityNotFoundException("No existe el producto " + item.menuItemId()));

        OrderItem orderItem = new OrderItem();
        orderItem.setOrderItemId(idService.nextAvailableId("ORDER_ITEM", "OrderItemID", orderItemRepository::existsById));
        orderItem.setQuantity(item.quantity());
        orderItem.setTicketId(ticketId);
        orderItem.setMenuItemId(menuItem.getMenuItemId());
        orderItem.setComments(joinComments(item.comments(), generalComments));
        orderItemRepository.save(orderItem);

        if (item.customData() != null) {
            CustomSundaeRequest data = item.customData();
            Sundae sundae = new Sundae();
            sundae.setCustomId(idService.nextAvailableId("SUNDAE", "CustomID", sundaeRepository::existsById));
            sundae.setMenuItemId(menuItem.getMenuItemId());
            sundae.setSyrup(data.syrup());
            sundae.setWhippedCream(data.whippedCream());
            sundae.setMixeable(data.mixeable());
            sundae.setSauceTopping(data.sauceTopping());
            sundae.setPlaceableTopping(data.placeableTopping());
            sundae.setPourableTopping(data.pourableTopping());
            sundaeRepository.save(sundae);
        }
    }

    private TicketDto buildTicketDto(Ticket ticket) {
        Employee employee = ticket.getEmployeeId() == null ? null : employeeRepository.findById(ticket.getEmployeeId()).orElse(null);
        Customer customer = ticket.getCustomerId() == null ? null : customerRepository.findById(ticket.getCustomerId()).orElse(null);
        Store store = ticket.getStoreId() == null ? null : storeRepository.findById(ticket.getStoreId()).orElse(null);
        Payment payment = ticket.getPaymentId() == null ? null : paymentRepository.findById(ticket.getPaymentId()).orElse(null);

        BigDecimal received = null;
        BigDecimal change = null;
        String card = null;
        String method = "Desconocido";

        if (payment != null && payment.getIsCash() != null && payment.getIsCash() == 1) {
            method = "Cash";
            CashPayment cash = cashPaymentRepository.findById(payment.getPaymentId()).orElse(null);
            if (cash != null) {
                received = cash.getReceived();
                change = cash.getChangeAmount();
            }
        } else if (payment != null) {
            method = "Card";
            CardPayment cardPayment = cardPaymentRepository.findById(payment.getPaymentId()).orElse(null);
            if (cardPayment != null && cardPayment.getCardNum() != null) {
                card = String.valueOf(cardPayment.getCardNum());
            }
        }

        List<TicketProductDto> products = orderItemRepository.findByTicketIdOrderByOrderItemIdAsc(ticket.getTicketId())
                .stream()
                .map(this::buildProductDto)
                .toList();

        return new TicketDto(
                ticket.getTicketId(),
                ticket.getOrderDate(),
                employee != null ? employee.getName() : "Desconocido",
                customer != null ? customer.getName() : "Desconocido",
                store != null ? store.getStoreName() : "Desconocida",
                method,
                payment != null ? payment.getAmount() : BigDecimal.ZERO,
                received,
                change,
                card,
                products
        );
    }

    private TicketProductDto buildProductDto(OrderItem orderItem) {
        MenuItem menuItem = menuItemRepository.findById(orderItem.getMenuItemId()).orElse(null);
        BigDecimal price = menuItem != null ? menuItem.getPrice() : BigDecimal.ZERO;
        BigDecimal subtotal = price.multiply(BigDecimal.valueOf(orderItem.getQuantity()));
        return new TicketProductDto(
                orderItem.getQuantity(),
                menuItem != null ? menuItem.getName() : "Producto eliminado",
                price,
                subtotal,
                orderItem.getComments()
        );
    }

    private String joinComments(String productComments, String generalComments) {
        String product = productComments == null ? "" : productComments.trim();
        String general = generalComments == null ? "" : generalComments.trim();
        if (!product.isBlank() && !general.isBlank()) {
            return product + "\nComentarios: " + general;
        }
        if (!general.isBlank()) {
            return general;
        }
        return product.isBlank() ? null : product;
    }

    private Long cardNumber(String cardLast4) {
        if (cardLast4 != null && cardLast4.matches("\\d{1,4}")) {
            return Long.valueOf(cardLast4);
        }
        return (long) (1000 + Math.random() * 9000);
    }

    private Map<String, Object> event(String type, Long ticketId, BigDecimal total) {
        Map<String, Object> event = new HashMap<>();
        event.put("type", type);
        event.put("ticketId", ticketId);
        event.put("total", total);
        event.put("createdAt", LocalDateTime.now().toString());
        return event;
    }
}
