# 14 · Health checks y balanceo de carga

Proyectos: [`app-authors`](../code/prog-distribuida/app-authors), [`app-books`](../code/prog-distribuida/app-books), [`deployment`](../code/prog-distribuida/deployment). Registro en Consul y Stork: [nota 13](13-2026-11-23-service-discovery.md).

## Health checks en Consul
- Cada servicio expone `GET /ping` → `pong` (`PingRest`).
- Al registrarse añade un check HTTP (`CheckOptions`) a `ServiceOptions`:

| Opción | Valor | Efecto |
|---|---|---|
| `setHttp` | `http://<host>:<puerto>/ping` | URL que Consul consulta |
| `setInterval` | `10s` | Frecuencia del check |
| `setDeregisterAfter` | `10s` | Tras ese tiempo en estado *critical* Consul da de baja la instancia (mínimo efectivo: 1 min) |

- `address` = `InetAddress.getLocalHost().getHostName()`: Consul debe poder resolver ese host para ejecutar el check.
- Instancia caída → check *critical* → Stork deja de devolverla; ya no depende solo del `ShutdownEvent` (cierre abrupto).

## Balanceo en el cliente (Stork)
- El REST Client usa un nombre lógico: `@RegisterRestClient(baseUri = "stork://authors-api")`.
- `authors-api` se configura en `application.properties` con dos modos de descubrimiento:

| Modo | `service-discovery.type` | Origen de instancias |
|---|---|---|
| Estático | `static` (`stork-service-discovery-static-list`) | `address-list=http://localhost:8070,http://localhost:8071` |
| Dinámico | `consul` | Consul; `application=app-authors` mapea el nombre lógico al nombre registrado |

- Ambos con `load-balancer.type=round-robin`; en Consul, `refresh-period=5s`.
- `AuthorRest` agrega el puerto al nombre (`"Nombre (8071)"`) para ver qué instancia respondió.
- API programática (`BookRest /test`): `Stork.getInstance().getService("authors-api")` → `getInstances()` → `getLoadBalancer().selectServiceInstance(...)`.
- Consulta directa al catálogo (`TestConfigRest /test2`): `ConsulClient.catalogServiceNodes("app-authors")`.

## Balanceo en el servidor: reverse proxy / gateway
| | Client-side | Server-side |
|---|---|---|
| Quién elige instancia | El cliente (Stork) | El proxy/gateway |
| Cliente conoce | Registro (Consul) | Solo la URL del gateway |
| Ejemplos | Stork, Spring Cloud LoadBalancer | Caddy, Traefik, Nginx, HAProxy |

- **API Gateway**: punto de entrada único; enruta por prefijo de ruta, balancea y verifica salud. Otras funciones: autenticación, TLS, rate limiting, agregación, logs. Sin lógica de negocio (riesgo de cuello de botella/monolito).
- **BFF** (*Backend for Frontend*): un gateway por tipo de cliente (web, móvil).
- **Service mesh** (Istio, Linkerd): proxy *sidecar* junto a cada servicio que gestiona descubrimiento, balanceo, reintentos y TLS fuera del código.

| Algoritmo | Criterio |
|---|---|
| Round robin | Turnos en orden |
| Weighted round robin | Turnos proporcionales a un peso |
| Least connections | Instancia con menos conexiones activas |
| Random | Al azar |
| IP hash | Mismo cliente → misma instancia |

### Caddy (balanceador estático)
- `Caddyfile`: escucha en `:9091`, `auto_https off`, log de acceso.
- `handle_path /app-authors*` → quita el prefijo y reenvía a `8070` y `8071`; `/app-books*` → `8080`.
- `reverse_proxy` con `lb_policy round_robin`, health check activo `health_uri /ping` cada `10s`.
- Estático: las instancias se listan a mano en el `Caddyfile`.
- Ejemplo: `http://localhost:9091/app-authors/authors` → `http://127.0.0.1:807x/authors`.

### Traefik (balanceador dinámico)
- Obtiene rutas e instancias de un *provider* (Consul, Docker, Kubernetes) sin editar la configuración.
- `traefik.yml` inicial: dashboard (`api.insecure`, `api.dashboard`), entrypoints `http :7070` y `traefik :8888` (dashboard).
