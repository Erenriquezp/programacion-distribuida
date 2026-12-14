package com.programacion.distribuida.customers.services.impl;

import com.programacion.distribuida.customers.db.Customer;
import com.programacion.distribuida.customers.dtos.CustomerDto;
import com.programacion.distribuida.customers.repo.CustomerRepository;
import com.programacion.distribuida.customers.repo.OrderRepository;
import com.programacion.distribuida.customers.services.interfaces.CustomerService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Transactional
public class CustomerServiceImpl implements CustomerService {

    final CustomerRepository customerRepository;
    final OrderRepository orderRepository;

    @Inject
    public CustomerServiceImpl(CustomerRepository customerRepository, OrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    CustomerDto toDto(Customer customer) {
        return CustomerDto.builder()
                .id(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .build();
    }

    public List<CustomerDto> findAll() {
        return customerRepository.streamAll()
                .map(this::toDto)
                .toList();
    }

    public Optional<CustomerDto> findByIdOptional(Long id) {
        return customerRepository.findByIdOptional(id)
                .map(this::toDto);
    }

    public CustomerDto create(CustomerDto dto) {
        var customer = new Customer();
        customer.setName(dto.getName());
        customer.setEmail(dto.getEmail());
        customerRepository.persist(customer);
        return toDto(customer);
    }

    public Optional<CustomerDto> update(Long id, CustomerDto dto) {
        return customerRepository.findByIdOptional(id)
                .map(customer -> {
                    customer.setName(dto.getName());
                    customer.setEmail(dto.getEmail());
                    return toDto(customer);
                });
    }

    public boolean delete(Long id) {
        if (orderRepository.existsByCustomer(id)) {
            throw new ClientErrorException("El cliente tiene pedidos", Response.Status.CONFLICT);
        }
        return customerRepository.deleteById(id);
    }
}
