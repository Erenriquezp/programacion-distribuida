# 04 · Serverless, arquitecturas y Twelve-Factor (I–IV)

## Serverless
- El desarrollador se centra en la lógica de negocio.
- El proveedor configura y gestiona la infraestructura que la app necesita.
- Basado en eventos: el código se ejecuta solo cuando llega un evento (modelo FaaS, ver [02](02-2026-10-15-cloud-native.md#modelos-de-servicio)).

| Ventajas | Desventajas |
|---|---|
| Pago solo por ejecución; escala a cero | *Cold start* (latencia del primer arranque) |
| Escalado automático | Funciones *stateless* y de duración limitada |
| Sin gestión de servidores | *Vendor lock-in*; depuración y pruebas locales difíciles |

## Arquitecturas

| Tipo | Característica |
|---|---|
| Monolítica | Un único componente desplegable |
| Multicapa (n-tier) | Modelo cliente-servidor: presentación → lógica de negocio → datos |
| Service-based | Pocos servicios de grano grueso agrupados por área; suelen compartir BD |
| Microservicios | Cada microservicio tiene su propia BD y se encarga de una funcionalidad específica (subdominio) |

### Microservicios (Lewis & Fowler)
- Organizados por **capacidades de negocio**; desplegables de forma independiente.
- Datos descentralizados (*database per service*); *smart endpoints, dumb pipes* (HTTP/REST, mensajería).
- Diseñados para el fallo; automatización de despliegue; gobierno descentralizado (cada equipo elige tecnología).

| | Monolito | Microservicios |
|---|---|---|
| Despliegue | Todo junto | Independiente por servicio |
| Escalado | Toda la app | Solo el servicio con carga |
| Fallo | Puede tumbar todo | Aislado (si hay resiliencia) |
| Complejidad | En el código | En la red: latencia, descubrimiento, consistencia, observabilidad |

## Tipos de aplicaciones

| Tipo | Descripción |
|---|---|
| Cloud-unready | No puede ejecutarse en la nube sin rediseño |
| Cloud-ready | Diseñada para un equipo local o como servicio *on-premise* (in situ), adaptada para correr en la nube |
| Cloud native | Diseñada específicamente para la nube; la unidad desplegable es el contenedor |

## Twelve-Factor App
Metodología publicada por Heroku (2011). Factores V–XII: [05](05-2026-10-26-12factores.md), [06](06-2026-10-29-12factores-arquitecturas.md).

| # | Factor | Regla |
|---|---|---|
| I | **Codebase** | Código bajo control de versiones (Git). Un repositorio por microservicio; el mismo código se despliega en varios ambientes. Código compartido entre apps → librería como dependencia |
| II | **Dependencies** | Declaradas explícitamente (Maven, Gradle) y aisladas: nunca depender de paquetes instalados en el sistema; simplifica la configuración del entorno |
| III | **Config** | Lo que varía entre despliegues (credenciales, URLs de backing services) va separado del código, en variables de entorno; nunca en el repositorio. Prueba: ¿se podría publicar el código sin exponer credenciales? |
| IV | **Backing services** | Servicios externos (BD, colas, caché) como recursos adjuntos accesibles por URL en la config: debe poder cambiarse uno local por uno gestionado por terceros sin modificar el código |
