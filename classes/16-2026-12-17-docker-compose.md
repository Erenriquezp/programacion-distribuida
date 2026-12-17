# 16 · Imágenes Docker y Compose

Proyectos: [`app-authors`](../code/prog-distribuida/app-authors), [`app-books`](../code/prog-distribuida/app-books), [`app-book-store`](../code/prog-distribuida/deployment/app-book-store). Conceptos de Docker: [nota 03](03-2026-10-16-propiedades-topologias.md); empaquetado `quarkus-app/`: [nota 10](10-2026-11-09-quarkus.md).

## Dockerfile (`src/main/docker/Dockerfile.jvm`)
```dockerfile
FROM eclipse-temurin:25.0.5.1_2-jre-alpine

ENV LANGUAGE='en_US:en'

RUN mkdir /app
WORKDIR /app

COPY build/quarkus-app/lib/ ./lib
COPY build/quarkus-app/quarkus ./quarkus
COPY build/quarkus-app/app/ ./app
COPY build/quarkus-app/quarkus-run.jar app.jar

CMD ["java", "-jar", "app.jar"]
```

| Instrucción | Función |
|---|---|
| `FROM` | Imagen base; basta un JRE porque el JAR ya está compilado |
| `ENV` | Variable de entorno fija en la imagen |
| `RUN` | Ejecuta un comando al **construir**; crea una capa |
| `WORKDIR` | Directorio de trabajo (lo crea si no existe: `mkdir /app` es opcional) |
| `COPY` | Copia del contexto de build a la imagen |
| `CMD` | Comando por defecto al **arrancar**; se reemplaza en `docker run` |

- Orden de las capas: `lib/` (cambia poco) antes que `app/` (cambia siempre) → el build reutiliza la caché.

| Base | Sistema | Módulo | Tamaño de la imagen final |
|---|---|---|---|
| `25.0.5.1_2-jre-alpine` | Alpine (musl) | `app-authors` | 396 MB |
| `25.0.5.1_2-jre-resolute` | Ubuntu 26.04 (glibc) | `app-books` | 559 MB |

## Construir y ejecutar
```bash
./gradlew quarkusBuild                                        # antes: genera build/quarkus-app/
cd app-authors
docker build -f src/main/docker/Dockerfile.jvm -t app-authors .
docker image ls
docker run --rm --name app-books1 app-books
```
- `-f`: ruta del Dockerfile · `-t`: nombre de la imagen (`latest` si no hay etiqueta) · `.`: contexto de build (la raíz del módulo).
- `--rm`: borra el contenedor al detenerse. Sin `-p` el puerto no es accesible desde el host.

## Compose (`deployment/app-book-store`)
| Servicio | Imagen | Acceso desde el navegador |
|---|---|---|
| `books-db` | `postgres` + `init.sql` | — |
| `consul` | `hashicorp/consul:2.1` | — |
| `authors` | `app-authors` | <http://localhost:8080/authors> |
| `books` | `app-books` | <http://localhost:8081/books> |

```yaml
  books:
    image: app-books
    environment:
      QUARKUS_DATASOURCE_JDBC_URL: jdbc:postgresql://books-db:5432/books-db
      QUARKUS_DATASOURCE_USERNAME: postgres
      QUARKUS_DATASOURCE_PASSWORD: postgres
      QUARKUS_HTTP_PORT: 8080
      CONSUL_HOST: consul
    ports:
      - "8081:8080"
    depends_on:
      books-db:
        condition: service_healthy
      consul:
        condition: service_healthy
```
- `docker compose up` (primer plano) · `docker compose up -d` (segundo plano) · `docker compose down` (detiene y borra).
- Compose crea una red propia con DNS: el **nombre del servicio** es el host (`books-db`).
- Dentro de un contenedor, `localhost` es el propio contenedor, no el equipo ni los demás servicios.
- `ports: "host:contenedor"` solo para lo que se usa desde fuera; `books-db` no publica `5432` porque solo la consumen `authors` y `books`.
- Dos contenedores pueden usar el mismo puerto interno (`8080`); solo debe ser distinto el del host.

### Configuración por variables de entorno
- MicroProfile Config: mayúsculas y todo carácter no alfanumérico → `_`. `quarkus.datasource.jdbc.url` → `QUARKUS_DATASOURCE_JDBC_URL`.
- Prioridad: propiedades `-D` > variables de entorno > `application.properties` > `microprofile-config.properties`.
- La misma imagen sirve para cualquier ambiente: factor III, [nota 04](04-2026-10-23-serverless-arquitecturas-12factores.md).

### Dependencias entre servicios
- `init.sql` montado en `/docker-entrypoint-initdb.d/` crea `authors`, `books`… solo con la base vacía; Flyway crea aparte `authors1` y `books1`.
- `books` obtiene los autores con `stork://authors-api` → Consul → `authors`: sin Consul no responde `/books`.
- `depends_on` solo ordena el arranque; con `condition: service_healthy` espera a que pase el `healthcheck`.
- `pg_isready -h localhost`: comprueba por TCP, que Postgres abre recién al terminar `init.sql`.

| Error | Causa |
|---|---|
| `relation "authors" does not exist` | `init.sql` no montado |
| `Connection refused 127.0.0.1:8500` | Falta Consul o `CONSUL_HOST` |
| `Connection to localhost:5432 refused` | URL de la base con `localhost` en vez de `books-db` |

## Modelo de datos completo
Diagrama: [`modelo-db.jpg`](../materials/modelo-db.jpg).

| Tabla | Clave | Referencias |
|---|---|---|
| `author` | `id` | — |
| `book` | `isbn` | — |
| `book_author` | `books_isbn` + `authors_id` | `book`, `author` (N:M) |
| `inventory` | `book_isbn` | `book` (1:1) |
| `customer` | `id` | — |
| `purchaseorder` | `id` | `customer` |
| `lineitem` | `order_id` + `idx` | `purchaseorder`, `book` |

- `version` en las tablas: bloqueo optimista de JPA (`@Version`).
- En `init.sql` los nombres van en plural (`authors`, `books`, `books_authors`) y `price` es `numeric(8,2)` en vez de `double precision`.
