# Spring Boot 4 + Spring Cloud Consul

## Gradle (Kotlin DSL)
```kotlin
plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
}

java { toolchain { languageVersion = JavaLanguageVersion.of(25) } }

extra["springCloudVersion"] = "2026.0.0"

dependencies {
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.cloud:spring-cloud-starter-consul-discovery")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:${property("springCloudVersion")}")
    }
}
```

## Main
```java
@SpringBootApplication
public class CustomersAppMain {
    static void main(String[] args) {   // sin public: Java 25
        SpringApplication.run(CustomersAppMain.class, args);
    }
}
```

## `application.yml`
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
- Se registra en Consul al iniciar con el nombre `spring.application.name`; health check en `/actuator/health`.

## Comandos
```bash
./gradlew :app-customers-spring:bootRun
./gradlew :app-customers-spring:bootJar   # build/libs/app-customers-spring-0.0.1-SNAPSHOT.jar
java -jar build/libs/app-customers-spring-0.0.1-SNAPSHOT.jar --server.port=8091
```
