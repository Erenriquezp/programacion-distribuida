package com.programacion.distribuida.customers.services.interfaces;

import com.programacion.distribuida.customers.dtos.NewOrderDto;
import com.programacion.distribuida.customers.dtos.OrderDto;

import java.util.List;
import java.util.Optional;

public interface OrderService {
    List<OrderDto> findByCustomer(Long customerId);
    Optional<OrderDto> findByIdOptional(Long id);
    OrderDto create(Long customerId, NewOrderDto dto);
}
