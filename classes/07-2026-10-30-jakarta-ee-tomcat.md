# 07 · Servidores de aplicaciones, MicroProfile y despliegue WAR

## Perfiles Jakarta EE
Especificaciones: <https://jakarta.ee/specifications>

| Perfil | Alcance | Ejemplo |
|---|---|---|
| Platform (Full) | Todas las especificaciones | Payara Server, WildFly |
| Web Profile | Subconjunto para apps web | TomEE |
| Core Profile | Mínimo para microservicios (CDI Lite, REST, JSON) | Quarkus |

- **Servidor de aplicaciones tradicional**: implementa el perfil completo; se le despliegan apps.
- **JeAS** (*Just enough Application Server*): solo las especificaciones que la app necesita.
- **Tomcat** no es servidor Jakarta EE completo: es un contenedor de Servlets/JSP.

## MicroProfile
Especificación de Eclipse Foundation para construir microservicios usando Jakarta EE (Config, Health, Metrics, Fault Tolerance, REST Client…). Es una especificación: el código es portable entre implementaciones.

| Base Jakarta (Core Profile) | APIs MicroProfile |
|---|---|
| CDI, REST, JSON-B, JSON-P, Annotations, Interceptors | Config, REST Client, Fault Tolerance, Health, Telemetry (métricas y trazas; reemplazó a OpenTracing en MP 6.0 y a Metrics en MP 7.0), OpenAPI, JWT Auth |

- Implementaciones: Quarkus, Payara Micro, Open Liberty, Helidon MP, WildFly.
- **Payara Micro** (bibliografía básica): runtime MicroProfile de un solo JAR; `java -jar payara-micro.jar --deploy app.war`; `--outputUberJar` genera un uber JAR; instancias en clúster automático (Hazelcast).

## Docker en Linux
- Instalación vía snap.
- Dockhand: interfaz web self-hosted para gestionar Docker (GitHub).

```bash
sudo apt update
sudo apt install openjdk-25-jre-headless
docker pull nginx
docker pull postgres
docker image ls
```

## Despliegue WAR en Tomcat 11
Proyecto: [`code/prog-distribuida/web01`](../code/prog-distribuida/web01). Gradle genera el `.war` con el plugin `war`.

1. Descargar Apache Tomcat 11 (Core, `tar.gz`) y descomprimir.
2. Habilitar el Manager en `conf/tomcat-users.xml`:
   ```xml
   <role rolename="manager-gui"/>
   <user username="tomcat" password="s3cret" roles="manager-gui"/>
   ```
3. Iniciar: `cd bin` → `./catalina.sh start` (segundo plano) o `./catalina.sh run` (primer plano).
4. Abrir `http://localhost:8080` → **Manager App** → iniciar sesión.
5. "Archivo WAR a desplegar" → seleccionar el `.war` → Desplegar.
6. Probar en `http://localhost:8080/web01-1.0-SNAPSHOT`.
