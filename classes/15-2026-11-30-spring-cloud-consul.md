# 15 · Spring Boot con Spring Cloud Consul

Proyecto: [`app-customers-spring`](../code/prog-distribuida/app-customers-spring) (8090). Consul y registro manual en Quarkus: [nota 13](13-2026-11-23-service-discovery.md); health checks: [nota 14](14-2026-11-26-balanceo-health-checks.md).

## Stack
| Elemento | Versión / valor |
|---|---|
| Spring Boot (plugin Gradle) | 4.2.0 |
| `io.spring.dependency-management` | 1.1.7 |
| Spring Cloud BOM | 2026.0.0 (`mavenBom` en `dependencyManagement`) |
| Starters | `spring-boot-starter`, `-webmvc`, `-actuator`, `spring-cloud-starter-consul-discovery` |

## Registro automático
- Con `spring-cloud-starter-consul-discovery` el servicio se registra y da de baja solo: no hace falta código como `AuthorsLifecycle`.
- Nombre del servicio = `spring.application.name` (`app-customers`).
- Health check: Consul consulta `/actuator/health` (lo expone Actuator).

```yaml
server:
  port: 8090
spring:
  application:
    name: app-customers
  cloud:
    consul:
      host: localhost
      port: 8500
```

| | Quarkus (`app-authors`) | Spring Boot (`app-customers`) |
|---|---|---|
| Registro | Manual: Vert.x `ConsulClient` en `StartupEvent` | Automático por el starter |
| Health check | `/ping` declarado en `CheckOptions` | `/actuator/health` |
| Config | `consul.host`/`consul.port` propios | `spring.cloud.consul.*` |

- `@SpringBootApplication` + `SpringApplication.run(...)`; `static void main` sin `public` (permitido desde Java 25, JEP 512).
