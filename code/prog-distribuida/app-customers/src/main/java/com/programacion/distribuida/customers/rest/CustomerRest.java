package com.programacion.distribuida.customers.rest;

import com.programacion.distribuida.customers.dtos.CustomerDto;
import com.programacion.distribuida.customers.dtos.NewOrderDto;
import com.programacion.distribuida.customers.dtos.OrderDto;
import com.programacion.distribuida.customers.services.interfaces.CustomerService;
import com.programacion.distribuida.customers.services.interfaces.OrderService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/customers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomerRest {

    final CustomerService customerService;
    final OrderService orderService;

    @Inject
    public CustomerRest(CustomerService customerService, OrderService orderService) {
        this.customerService = customerService;
        this.orderService = orderService;
    }

    @GET
    public List<CustomerDto> findAll() {
        return customerService.findAll();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        return customerService.findByIdOptional(id)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    @POST
    public Response create(CustomerDto dto) {
        validate(dto);
        return Response.status(Response.Status.CREATED)
                .entity(customerService.create(dto))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, CustomerDto dto) {
        validate(dto);
        return customerService.update(id, dto)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        var status = customerService.delete(id) ? Response.Status.NO_CONTENT : Response.Status.NOT_FOUND;
        return Response.status(status).build();
    }

    @GET
    @Path("/{id}/orders")
    public List<OrderDto> findOrders(@PathParam("id") Long id) {
        return orderService.findByCustomer(id);
    }

    @POST
    @Path("/{id}/orders")
    public Response createOrder(@PathParam("id") Long id, NewOrderDto dto) {
        return Response.status(Response.Status.CREATED)
                .entity(orderService.create(id, dto))
                .build();
    }

    void validate(CustomerDto dto) {
        if (dto == null || dto.getName() == null || dto.getName().isBlank()) {
            throw new BadRequestException("El cliente necesita name");
        }
    }
}
