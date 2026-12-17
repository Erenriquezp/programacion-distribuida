# Docker: imágenes y Compose (Quarkus)

## Dockerfile JVM
`src/main/docker/Dockerfile.jvm`:
```dockerfile
FROM eclipse-temurin:25.0.5.1_2-jre-alpine
ENV LANGUAGE='en_US:en'
WORKDIR /app
COPY build/quarkus-app/lib/ ./lib
COPY build/quarkus-app/quarkus ./quarkus
COPY build/quarkus-app/app/ ./app
COPY build/quarkus-app/quarkus-run.jar app.jar
CMD ["java", "-jar", "app.jar"]
```
- Bases: `-jre-alpine` (musl, más pequeña) o `-jre-resolute` (Ubuntu 26.04, glibc).
- Copiar `lib/` antes que `app/` aprovecha la caché de capas.

## Comandos
```bash
./gradlew :app-authors:quarkusBuild       # primero: genera build/quarkus-app/
cd app-authors
docker build -f src/main/docker/Dockerfile.jvm -t app-authors .
docker image ls
docker run --rm --name app-authors1 -p 8070:8070 app-authors
docker logs -f app-authors1
docker stop app-authors1
```

## Compose
```yaml
services:
  books-db:
    image: postgres
    environment:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
      POSTGRES_DB: books-db
  authors:
    image: app-authors
    environment:
      QUARKUS_DATASOURCE_JDBC_URL: jdbc:postgresql://books-db:5432/books-db
      QUARKUS_DATASOURCE_USERNAME: postgres
      QUARKUS_DATASOURCE_PASSWORD: postgres
      QUARKUS_HTTP_PORT: 8080
    ports:
      - "8080:8080"
```
```bash
docker compose up            # primer plano
docker compose up -d         # segundo plano
docker compose ps -a
docker compose logs -f authors
docker compose down          # -v borra también los volúmenes
```
- Host entre contenedores = nombre del servicio (`books-db`), no `localhost`.
- `ports: "host:contenedor"` solo para acceder desde fuera de la red de Compose.

Datos iniciales de Postgres (solo si la base está vacía):
```yaml
    volumes:
      - ../db/init.sql:/docker-entrypoint-initdb.d/init.sql:ro
```

Esperar a que la base esté lista:
```yaml
  books-db:
    healthcheck:
      test: ["CMD", "pg_isready", "-h", "localhost", "-U", "postgres", "-d", "books-db"]
      interval: 3s
      retries: 20
  authors:
    depends_on:
      books-db:
        condition: service_healthy
```
- `-h localhost` obliga a comprobar por TCP: así no da listo mientras aún se ejecuta `init.sql`.

Consul dentro de Compose (los servicios usan `CONSUL_HOST: consul`):
```yaml
  consul:
    image: hashicorp/consul:2.1
    command: agent -dev -client=0.0.0.0
    healthcheck:
      test: ["CMD", "consul", "members"]
      interval: 3s
      retries: 20
```

## Configuración por variables de entorno
- Mayúsculas y no alfanuméricos → `_`: `quarkus.http.port` → `QUARKUS_HTTP_PORT`, `consul.host` → `CONSUL_HOST`.
- Prioridad: `-D` > variables de entorno > `application.properties` > `microprofile-config.properties`.

## Errores

| Síntoma | Causa |
|---|---|
| `COPY build/quarkus-app/...: not found` | Falta `quarkusBuild` o el contexto no es la raíz del módulo |
| `Connection to localhost:5432 refused` | Dentro del contenedor `localhost` es el propio contenedor: usar el nombre del servicio |
| `relation "authors" does not exist` | `init.sql` no está montado en la base |
| `port is already allocated` | Otro contenedor o proceso usa el puerto del host |
