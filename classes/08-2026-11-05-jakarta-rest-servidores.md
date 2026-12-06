# 08 · Jakarta REST: servidor de aplicaciones y servidor embebido

## Modelos de despliegue

| Modelo | Idea | Módulo |
|---|---|---|
| Aplicación tradicional | Llevar la app al servidor | `web01` (WAR en TomEE) |
| Distribuida | Llevar el servidor a la app | `web02` (RESTEasy + Undertow) |

## REST (Fielding)
Estilo arquitectónico basado en **recursos** identificados por URI y manipulados con verbos HTTP; representación usual JSON.

| Restricción | Idea |
|---|---|
| Cliente-servidor | Separación de responsabilidades |
| Stateless | Cada petición lleva todo lo necesario; el servidor no guarda sesión |
| Cacheable | Respuestas marcan si se pueden cachear |
| Interfaz uniforme | URIs, verbos estándar, representaciones, HATEOAS |
| Sistema en capas | Proxies/gateways intermedios transparentes |
| Code on demand (opcional) | El servidor puede enviar código ejecutable |

| Verbo | Uso | Seguro | Idempotente |
|---|---|---|---|
| GET | Leer | Sí | Sí |
| POST | Crear | No | No |
| PUT | Reemplazar | No | Sí |
| PATCH | Modificar parcial | No | No |
| DELETE | Eliminar | No | Sí |

- Códigos: 200 OK, 201 Created, 204 No Content, 400 Bad Request, 404 Not Found, 500 Internal Server Error, 503 Service Unavailable.
- Modelo de madurez de Richardson: 0 (un endpoint, RPC) → 1 (recursos) → 2 (verbos HTTP) → 3 (HATEOAS).
- **OpenAPI**: contrato que describe la API (rutas, tipos, códigos); MicroProfile OpenAPI lo genera desde las anotaciones (Swagger UI).

## Jakarta RESTful Web Services
Estándar mínimo para exponer recursos REST: `jakarta.ws.rs:jakarta.ws.rs-api:4.0.0`.
- La dependencia es solo la **API**: en ejecución hace falta una implementación.
- Tomcat no la incluye ([nota 07](07-2026-10-30-jakarta-ee-tomcat.md)); un servidor con Web Profile sí.

| Anotación / clase | Función |
|---|---|
| `@ApplicationPath("/api")` + `extends Application` | Prefijo de la app REST |
| `@Path("/hola")`, `@Path("/{name}")` | Ruta del recurso y del método |
| `@GET`, `@Produces("text/plain")` | Verbo HTTP y tipo de respuesta |
| `@PathParam("name")` | Parámetro de la ruta |
| `@POST`, `@PUT`, `@DELETE`, `@Consumes` | Resto de verbos y tipo de la petición |
| `@QueryParam`, `Response` | Parámetro `?x=`; respuesta con código y cuerpo (`Response.ok(...)`, `status(404)`) |

## `web01`: WAR en servidor de aplicaciones
- Proyecto: [`web01`](../code/prog-distribuida/web01), paquete `com.prog.web01`.
- Cambiar la dependencia a `compileOnly`: el servidor aporta la implementación y la API no va en el WAR.
- Servidores con implementación: Apache TomEE 10.2.0 Web Profile, GlassFish Web 8.0.5.

```bash
chmod +x catalina.sh
./catalina.sh run
```

Prueba: `http://localhost:8080/web01-1.0-SNAPSHOT/api/hola/nino`

## `web02`: servidor embebido
- Proyecto: [`web02`](../code/prog-distribuida/web02). Dependencias: `resteasy-core` y `resteasy-undertow` 7.0.5.Final.
- `SeBootstrap` (Java SE Bootstrap de Jakarta REST) arranca la app con host, puerto y protocolo desde un `main`.
- `MiAplicacionRest.getClasses()` registra los recursos explícitamente.
- `Thread.currentThread().join()` mantiene vivo el proceso.
- Plugin `application` → Gradle: `web02 > Tasks > distribution > installDist`.

```bash
cd web02/build/install/web02/bin
./web02 com.prog.web02.Web02Main
```

- La clase principal se pasa como argumento porque `build.gradle.kts` no define `mainClass`.

## Servidores embebidos y empaquetado
- Servidores embebibles: Undertow (RESTEasy, WildFly), Jetty, Netty/Vert.x (Quarkus, Helidon), Tomcat embebido (Spring Boot).

| Empaquetado | Contenido | Ejemplo |
|---|---|---|
| WAR (*thin*) | Solo la app; el servidor la aloja | `web01` en TomEE |
| Fat / uber JAR | App + dependencias + servidor en un JAR | `web03-all.jar`, Spring Boot `bootJar` |
| Hollow JAR | Solo el runtime; la app se pasa aparte | `payara-micro.jar --deploy app.war` |
| Fast-jar (Quarkus) | `quarkus-run.jar` + `lib/` separadas: arranque rápido y capas Docker reutilizables | `app-authors` |
