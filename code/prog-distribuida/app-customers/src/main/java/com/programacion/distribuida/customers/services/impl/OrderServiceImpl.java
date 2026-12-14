package com.programacion.distribuida.customers.services.impl;

import com.programacion.distribuida.customers.clients.BookRestClient;
import com.programacion.distribuida.customers.db.PurchaseOrder;
import com.programacion.distribuida.customers.dtos.BookDto;
import com.programacion.distribuida.customers.dtos.LineItemDto;
import com.programacion.distribuida.customers.dtos.NewOrderDto;
import com.programacion.distribuida.customers.dtos.OrderDto;
import com.programacion.distribuida.customers.repo.CustomerRepository;
import com.programacion.distribuida.customers.repo.OrderRepository;
import com.programacion.distribuida.customers.services.interfaces.OrderService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class OrderServiceImpl implements OrderService {

    final OrderRepository orderRepository;
    final CustomerRepository customerRepository;
    final BookRestClient bookRestClient;

    @Inject
    public OrderServiceImpl(OrderRepository orderRepository,
                            CustomerRepository customerRepository,
                            @RestClient BookRestClient bookRestClient) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.bookRestClient = bookRestClient;
    }

    public List<OrderDto> findByCustomer(Long customerId) {
        if (customerRepository.findByIdOptional(customerId).isEmpty()) {
            throw new NotFoundException("No existe el cliente " + customerId);
        }
        // Cada libro se consulta una sola vez aunque se repita en varios pedidos
        Map<String, BookDto> books = new HashMap<>();
        return orderRepository.findByCustomer(customerId)
                .stream()
                .map(order -> toDto(order, books))
                .toList();
    }

    public Optional<OrderDto> findByIdOptional(Long id) {
        return orderRepository.findWithItems(id)
                .map(order -> toDto(order, new HashMap<>()));
    }

    public OrderDto create(Long customerId, NewOrderDto dto) {
        validate(dto);

        var customer = customerRepository.findByIdOptional(customerId)
                .orElseThrow(() -> new NotFoundException("No existe el cliente " + customerId));

        var order = new PurchaseOrder();
        order.setCustomer(customer);
        order.setStatus(PurchaseOrder.STATUS_PLACED);
        order.setPlacedOn(LocalDateTime.now());

        Map<String, BookDto> books = new HashMap<>();
        var total = BigDecimal.ZERO;
        for (var item : dto.getItems()) {
            var book = books.computeIfAbsent(item.getIsbn(), isbn -> findBook(isbn)
                    .orElseThrow(() -> new BadRequestException("No existe el libro " + isbn)));
            total = total.add(book.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            order.addItem(item.getIsbn(), item.getQuantity());
        }
        order.setTotal(toTotal(total));

        orderRepository.persist(order);
        return toDto(order, books);
    }

    // La columna total es entera: se redondea
    Integer toTotal(BigDecimal total) {
        try {
            return total.setScale(0, RoundingMode.HALF_UP).intValueExact();
        } catch (ArithmeticException e) {
            throw new BadRequestException("El total del pedido es demasiado grande");
        }
    }

    void validate(NewOrderDto dto) {
        if (dto == null || dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BadRequestException("El pedido no tiene items");
        }
        for (var item : dto.getItems()) {
            if (item == null || item.getIsbn() == null || item.getIsbn().isBlank()
                    || item.getQuantity() == null || item.getQuantity() < 1) {
                throw new BadRequestException("Cada item necesita isbn y quantity mayor que 0");
            }
        }
    }

    Optional<BookDto> findBook(String isbn) {
        try {
            return Optional.of(bookRestClient.findByIsbn(isbn));
        } catch (WebApplicationException e) {
            if (e.getResponse().getStatus() == 404) {
                return Optional.empty();
            }
            throw e;
        }
    }

    OrderDto toDto(PurchaseOrder order, Map<String, BookDto> books) {
        var items = order.getItems()
                .stream()
                .map(item -> LineItemDto.builder()
                        .idx(item.getId().getIdx())
                        .quantity(item.getQuantity())
                        .book(books.computeIfAbsent(item.getBookIsbn(), isbn -> findBook(isbn)
                                .orElseGet(() -> BookDto.builder().isbn(isbn).build())))
                        .build())
                .toList();

        return OrderDto.builder()
                .id(order.getId())
                .customerId(order.getCustomer().getId())
                .placedOn(order.getPlacedOn())
                .deliveredOn(order.getDeliveredOn())
                .status(order.getStatus())
                .total(order.getTotal())
                .items(items)
                .build();
    }
}
