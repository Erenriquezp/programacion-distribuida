package com.programacion.distribuida.customers.rest;

import io.smallrye.stork.api.NoServiceInstanceFoundException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.ClientWebApplicationException;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.util.Map;

public class ErrorMapper {

    @ServerExceptionMapper
    public Response map(WebApplicationException e) {
        return error(e.getResponse().getStatus(), e.getMessage());
    }

    // app-books respondio con error
    @ServerExceptionMapper
    public Response map(ClientWebApplicationException e) {
        return error(502, "app-books respondio " + e.getResponse().getStatus());
    }

    // app-books no responde o no tiene instancias sanas en Consul
    @ServerExceptionMapper({ProcessingException.class, NoServiceInstanceFoundException.class})
    public Response map(RuntimeException e) {
        return error(503, "app-books no disponible");
    }

    private Response error(int status, String message) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("error", String.valueOf(message)))
                .build();
    }
}
