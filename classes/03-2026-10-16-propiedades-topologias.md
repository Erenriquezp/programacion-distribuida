# 03 · Propiedades Cloud Native y topologías

- **Cloud**: *dónde* se ejecutan las aplicaciones.
- **Cloud Native**: *cómo* se construyen y ejecutan.

## Propiedades (CNCF)

| Propiedad | Definición |
|---|---|
| **Scalability** | Escalado horizontal: más instancias detrás de un balanceador de carga. Las instancias son *stateless*; el estado vive en un nodo dedicado (BD, caché). Hay que resolver *dónde* está cada instancia (IP → registro/descubrimiento) |
| **Loose coupling** | Las partes del sistema (módulos, capas, servicios) tienen poco o ningún conocimiento entre sí |
| **Resilience** | El software sigue disponible aunque existan fallos |
| **Observability** | Medida de qué tan bien se infiere el estado interno a partir de las salidas externas: métricas, logs, trazas. Prácticas: monitoring, alerting, tracing, log aggregation |
| **Manageability** | Facilidad con que una entrada externa cambia el estado o comportamiento del sistema; desplegar y actualizar mientras sigue en ejecución |

## Topologías

### Problema
Una app depende de un entorno específico (SO, JDK, etc.); dedicar una máquina por app es ineficiente.

### Virtualización

| Hipervisor | Se ejecuta sobre | Ejemplo |
|---|---|---|
| Tipo 1 (bare metal) | Hardware | VMware ESXi, Hyper-V |
| Tipo 2 (hosted) | Sistema operativo anfitrión | VirtualBox |

La virtualización proporciona la infraestructura (IaaS) sobre la que se ejecutan los contenedores.

### Contenedores
> Paquete que incluye todo lo necesario para ejecutar una aplicación. Comparte el kernel del host que lo ejecuta.

| | Máquina virtual | Contenedor |
|---|---|---|
| Kernel | Propio (SO invitado completo) | Compartido con el host |
| Peso / arranque | Pesada, lenta | Ligero, rápido |

- Una app se divide en módulos; cada uno corre en su contenedor, pudiendo compartir máquina.
- Aislamiento en Linux: **namespaces** (qué ve el proceso: PID, red, FS) y **cgroups** (cuánto consume: CPU, memoria).

### Docker
| Concepto | Definición |
|---|---|
| Imagen | Plantilla inmutable de solo lectura formada por **capas** |
| Contenedor | Instancia en ejecución de una imagen (capa escribible encima) |
| Dockerfile | Receta de la imagen: `FROM`, `COPY`, `RUN`, `ENV`, `EXPOSE`, `ENTRYPOINT`/`CMD` |
| Registry | Repositorio de imágenes (Docker Hub, GHCR); `docker pull/push` |
| Multi-stage build | Una etapa compila (JDK + Gradle) y otra solo copia el artefacto (JRE): imagen final pequeña |
| Volumen | Almacenamiento persistente fuera del ciclo de vida del contenedor |
| Docker Compose | Define y levanta varios contenedores con un YAML (`docker compose up -d`) |

- Relación con Twelve-Factor: la imagen es el *release* (factor V); config por variables de entorno (III).

### Orquestación
Herramientas: Kubernetes, Docker Swarm, Apache Mesos.
- Gestión del clúster (crear/destruir VM/nodos).
- Programar (*scheduling*) y desplegar contenedores.
- Escalar contenedores dinámicamente.
- Crear redes para que los contenedores se comuniquen.
- Configuración declarativa mediante archivos YAML.

### Kubernetes
- Modelo **declarativo**: se describe el estado deseado (YAML, `kubectl apply -f`) y los controladores reconcilian el estado actual con él.
- **Control plane**: API server, etcd (estado del clúster), scheduler, controller manager. **Nodos**: kubelet, kube-proxy, container runtime.

| Objeto | Función |
|---|---|
| Pod | Unidad mínima: uno o más contenedores que comparten red y volúmenes |
| ReplicaSet | Mantiene N réplicas de un Pod |
| Deployment | Gestiona ReplicaSets: escalado, rolling update, rollback |
| Service | IP/DNS estable y balanceo hacia los Pods (ClusterIP, NodePort, LoadBalancer): service discovery nativo |
| Ingress | Entrada HTTP externa enrutada por host/ruta |
| ConfigMap / Secret | Configuración y datos sensibles externos a la imagen |
| Namespace | Aislamiento lógico de recursos |

- Probes: **liveness** (reiniciar si falla), **readiness** (sacar del balanceo), **startup**.
