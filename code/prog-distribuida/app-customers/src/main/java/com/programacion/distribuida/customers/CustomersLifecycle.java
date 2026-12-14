package com.programacion.distribuida.customers;

import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import io.vertx.core.Vertx;
import io.vertx.ext.consul.CheckOptions;
import io.vertx.ext.consul.ConsulClient;
import io.vertx.ext.consul.ConsulClientOptions;
import io.vertx.ext.consul.ServiceOptions;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class CustomersLifecycle {

    @Inject
    @ConfigProperty(name = "consul.host", defaultValue = "127.0.0.1")
    String consulHost;

    @Inject
    @ConfigProperty(name = "consul.port", defaultValue = "8500")
    Integer consulPort;

    @Inject
    @ConfigProperty(name = "quarkus.http.port", defaultValue = "8090")
    Integer appPort;

    @Inject
    @ConfigProperty(name = "app.name", defaultValue = "app-customers")
    String appName;

    @Inject
    Vertx vertx;

    ConsulClient consulClient;
    String hostName;
    String serviceId;

    @PostConstruct
    public void construct() throws UnknownHostException {
        hostName = InetAddress.getLocalHost().getHostName();
        serviceId = "%s-%s:%d".formatted(appName, hostName, appPort);
        consulClient = ConsulClient.create(vertx, new ConsulClientOptions()
                .setHost(consulHost)
                .setPort(consulPort));
    }

    public void init(@Observes StartupEvent event) {
        System.out.println("Customers service is starting...");

        var checkOptions = new CheckOptions()
                .setHttp("http://%s:%d/ping".formatted(hostName, appPort))
                .setInterval("10s")
                .setDeregisterAfter("10s");

        var serviceOptions = new ServiceOptions()
                .setName(appName)
                .setId(serviceId)
                .setAddress(hostName)
                .setPort(appPort)
                .setCheckOptions(checkOptions);

        consulClient.registerService(serviceOptions)
                .onSuccess(v -> System.out.println("Service registered in Consul with ID: " + serviceId))
                .onFailure(err -> System.err.println("Failed to register service in Consul: " + err.getMessage()));
    }

    public void destroy(@Observes ShutdownEvent event) {
        System.out.println("Customers service is stopping...");

        try {
            // Se espera la respuesta: Vert.x se cierra en cuanto termina este metodo
            consulClient.deregisterService(serviceId)
                    .toCompletionStage()
                    .toCompletableFuture()
                    .get(5, TimeUnit.SECONDS);
            System.out.println("Service unregistered from Consul with ID: " + serviceId);
        } catch (Exception e) {
            System.err.println("Failed to unregister service from Consul: " + e.getMessage());
        }
    }
}
