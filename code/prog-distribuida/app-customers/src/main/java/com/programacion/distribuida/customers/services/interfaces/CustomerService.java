package com.programacion.distribuida.customers.services.interfaces;

import com.programacion.distribuida.customers.dtos.CustomerDto;

import java.util.List;
import java.util.Optional;

public interface CustomerService {
    List<CustomerDto> findAll();
    Optional<CustomerDto> findByIdOptional(Long id);
    CustomerDto create(CustomerDto dto);
    Optional<CustomerDto> update(Long id, CustomerDto dto);
    boolean delete(Long id);
}
