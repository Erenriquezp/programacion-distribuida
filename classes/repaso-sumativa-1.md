# Repaso · Sumativa final 1 (teórica, jue 2026-12-10 7:00)

## Prioridad
| Prioridad | Tema | Nota |
|---|---|---|
| Alta | Cloud computing (NIST, modelos de servicio/despliegue), propiedades Cloud Native | [02](02-2026-10-15-cloud-native.md), [03](03-2026-10-16-propiedades-topologias.md) |
| Alta | Twelve-Factor (los 12 con ejemplo) | [04](04-2026-10-23-serverless-arquitecturas-12factores.md), [05](05-2026-10-26-12factores.md), [06](06-2026-10-29-12factores-arquitecturas.md) |
| Alta | Arquitecturas, microservicios, serverless | [04](04-2026-10-23-serverless-arquitecturas-12factores.md) |
| Alta | Servidor de aplicaciones vs embebido, perfiles Jakarta, MicroProfile, REST | [07](07-2026-10-30-jakarta-ee-tomcat.md), [08](08-2026-11-05-jakarta-rest-servidores.md) |
| Media | Contenedores, Docker, Kubernetes | [03](03-2026-10-16-propiedades-topologias.md) |
| Media | Quarkus, CDI, MP Config, REST Client | [10](10-2026-11-09-quarkus.md), [11](11-2026-11-16-rest-client.md) |
| Media | Service discovery, gateway, balanceo, health checks | [13](13-2026-11-23-service-discovery.md), [14](14-2026-11-26-balanceo-health-checks.md), [15](15-2026-11-30-spring-cloud-consul.md) |

## Autoevaluación
Responde en voz alta antes de mirar la respuesta.

### Cloud y Cloud Native
1. **¿Qué diferencia hay entre cloud y cloud native?** Cloud es *dónde* se ejecuta la app; cloud native es *cómo* se construye y se opera.
2. **¿Cuáles son las 5 características del NIST?** Autoservicio bajo demanda, acceso amplio por red, pool de recursos, elasticidad rápida y servicio medido.
3. **¿Qué controla el cliente en IaaS, PaaS y SaaS?** IaaS: SO y apps (no el hardware). PaaS: solo la app y su config. SaaS: nada, solo la usa.
4. **¿En qué se diferencian escalabilidad y elasticidad?** Escalabilidad: capacidad de crecer añadiendo recursos. Elasticidad: añadirlos y quitarlos automáticamente según la demanda.
5. **¿Por qué una instancia debe ser stateless para escalar horizontalmente?** Porque cualquier instancia debe poder atender cualquier petición y ser reemplazada; el estado va a un backing service.
6. **¿Qué es la observabilidad y cuáles son sus 3 señales?** Inferir el estado interno a partir de las salidas. Señales: métricas, logs y trazas.
7. **¿Qué diferencia hay entre una VM y un contenedor?** La VM trae su propio kernel (SO invitado) sobre un hipervisor; el contenedor comparte el kernel del host y aísla con namespaces y cgroups.
8. **¿Qué diferencia hay entre un hipervisor tipo 1 y uno tipo 2?** El tipo 1 corre sobre el hardware (ESXi, Hyper-V); el tipo 2 corre sobre un SO anfitrión (VirtualBox).
9. **¿Qué aporta un orquestador?** Scheduling, escalado, red entre contenedores, autorreparación y configuración declarativa (YAML).
10. **¿Qué diferencia hay entre imagen y contenedor?** La imagen es la plantilla inmutable por capas; el contenedor es su instancia en ejecución.
11. **¿Para qué sirven Pod, Deployment y Service?** Pod: unidad mínima. Deployment: mantiene las réplicas y hace rolling update. Service: IP/DNS estable con balanceo.
12. **¿Qué diferencia hay entre liveness y readiness?** Si falla liveness, Kubernetes reinicia el contenedor; si falla readiness, lo saca del balanceo sin reiniciarlo.

### Arquitecturas y serverless
13. **¿Qué diferencia hay entre service-based y microservicios?** Service-based: pocos servicios grandes que suelen compartir BD. Microservicios: muchos servicios pequeños, uno por subdominio, cada uno con su BD.
14. **¿Cuáles son las desventajas de los microservicios?** Complejidad de red: latencia, descubrimiento, consistencia de datos y observabilidad distribuida.
15. **¿Cuáles son las ventajas y desventajas de serverless?** Ventajas: pago por ejecución, escala a cero, sin servidores que gestionar. Desventajas: cold start, vendor lock-in, funciones stateless y de duración limitada.
16. **¿Qué diferencia hay entre una app cloud-ready y una cloud native?** Cloud-ready: adaptada para correr en la nube. Cloud native: diseñada para la nube, con el contenedor como unidad de despliegue.

### Twelve-Factor
17. **¿Dónde va la configuración y por qué?** En variables de entorno, fuera del código: así el mismo build sirve en todos los ambientes y no se filtran credenciales.
18. **¿Qué pasa en build, release y run?** Build genera el artefacto (JAR); release lo combina con la config (imagen); run lo ejecuta. Las releases son inmutables.
19. **¿Qué factor violan las sticky sessions?** El VI (Processes), porque guardan estado en el proceso.
20. **¿Qué es port binding?** La app es autocontenida y expone HTTP enlazándose a un puerto con un servidor embebido.
21. **¿Cómo se escala según el factor VIII?** Horizontalmente con el modelo de procesos: más instancias de cada tipo de proceso.
22. **¿Qué es disposability?** Arrancar rápido, cerrarse en orden con `SIGTERM` y tolerar una muerte súbita.
23. **¿Cuáles son las 3 brechas de dev/prod parity?** Tiempo, personal y herramientas.
24. **¿Cómo se tratan los logs?** Como un flujo de eventos a stdout; un agente externo los recolecta (Fluentd, Logstash).
25. **Da un ejemplo de admin process.** Las migraciones con Flyway: scripts versionados en el repositorio y ejecutados con la misma release.
26. **¿Qué factores añade *Beyond the Twelve-Factor App*?** API first, Telemetry, y Authentication & authorization.

### Desarrollo cloud native
27. **¿Qué diferencia hay entre servidor de aplicaciones y servidor embebido?** Con servidor de aplicaciones se lleva la app al servidor (WAR en TomEE); con servidor embebido se lleva el servidor a la app (JAR ejecutable).
28. **¿Qué diferencia hay entre los perfiles Platform, Web y Core?** Platform: todas las specs. Web: subconjunto para apps web. Core: mínimo para microservicios (CDI Lite, REST, JSON).
29. **¿Por qué Tomcat no basta para ejecutar Jakarta REST?** Porque es un contenedor de Servlets/JSP y no incluye una implementación de Jakarta REST.
30. **¿Qué es MicroProfile y cuáles son sus APIs?** Specs para microservicios sobre Jakarta Core: Config, REST Client, Fault Tolerance, Health, Telemetry, OpenAPI y JWT.
31. **¿Qué diferencia hay entre uber JAR, hollow JAR y WAR?** Uber JAR: todo junto. Hollow JAR: solo el runtime, con la app aparte. WAR: solo la app, que aloja un servidor.
32. **¿Cuáles son las restricciones REST?** Cliente-servidor, stateless, cacheable, interfaz uniforme, sistema en capas y code on demand (opcional).
33. **¿Qué verbos HTTP son idempotentes?** GET, PUT y DELETE. POST no lo es.
34. **¿Qué diferencia hay entre `@PathParam` y `@QueryParam`?** `@PathParam` toma el valor de la ruta (`/find/{isbn}`); `@QueryParam`, de la query (`?isbn=`).
35. **¿Qué aporta Quarkus frente a un servidor tradicional?** Procesa en tiempo de build (ArC, quarkus-rest), arranca rápido, ofrece dev mode con live coding y empaqueta en fast-jar.
36. **¿Qué es la inyección de dependencias?** El contenedor CDI crea los beans y los inyecta con `@Inject`; esto reduce el acoplamiento.
37. **¿Qué diferencia hay entre `@ApplicationScoped`, `@RequestScoped` y `@Dependent`?** Una instancia para toda la app, una por petición, o una nueva en cada inyección.

### Patrones (ya vistos en clase)
38. **¿Qué ordinales usa MicroProfile Config y cuál gana?** `-D` (400) > variables de entorno (300) > `microprofile-config.properties` (100); en Quarkus, `application.properties` vale 250.
39. **¿Cómo funciona MicroProfile REST Client?** Se declara una interfaz con anotaciones JAX-RS y el runtime genera la implementación; la URL va en la config.
40. **¿Qué diferencia hay entre client-side y server-side discovery?** En client-side el cliente consulta el registro y balancea (Stork); en server-side lo hace un gateway o router.
41. **¿Qué diferencia hay entre self-registration y third-party registration?** Self-registration: el servicio se registra solo (`StartupEvent`). Third-party: lo registra otro componente, como Kubernetes.
42. **¿Para qué sirve un health check en Consul?** Para detectar instancias caídas (estado *critical*), sacarlas del descubrimiento y darlas de baja.
43. **¿Qué hace un API Gateway?** Es el punto de entrada único: enruta, balancea, autentica, termina TLS y aplica rate limiting.
44. **¿Qué diferencia hay entre Caddy y Traefik?** Caddy es estático (instancias escritas en el `Caddyfile`); Traefik es dinámico (lee las instancias de un provider como Consul o Kubernetes).
45. **¿En qué se diferencia Spring Cloud Consul del registro hecho en Quarkus?** En Spring Cloud Consul el starter registra automáticamente y el health check es `/actuator/health`; en Quarkus se escribió el registro a mano con Vert.x.

## Confusiones típicas
- **Escalado:** vertical es una máquina más grande; horizontal es más instancias, y es el que se usa en cloud native.
- **Despliegue vs. servicio:** los modelos de despliegue (privada, pública, híbrida, comunitaria) no son modelos de servicio (IaaS, PaaS, SaaS).
- **Spec vs. implementación:** Jakarta REST es la spec; RESTEasy y Jersey la implementan. Lo mismo pasa con CDI y ArC/Weld.
- **Reiniciar vs. dejar de recibir tráfico:** que falle liveness reinicia el contenedor; que falle readiness solo lo saca del balanceo.
- **Factores III y IV:** la config (III) es el *valor* (la URL); el backing service (IV) es el *recurso* al que apunta.
