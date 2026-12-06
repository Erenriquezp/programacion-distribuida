# 02 · Aplicaciones Cloud Native

## Contexto
Sistemas altamente distribuidos que se ejecutan en la nube:
- Varias aplicaciones en distintos nodos que se comunican por red.
- Entornos dinámicos y cambio constante: deben resistir fallos y cambios.

## Modelo Cloud Native

| Elemento | Contenido |
|---|---|
| **The Cloud** (plataforma) | Infraestructura TI: IaaS, PaaS, SaaS… |
| **Topologies** | Contenedores, orquestación, serverless |
| **Application properties** | Scalability, loose coupling, resilience, observability, manageability → ver [03](03-2026-10-16-propiedades-topologias.md) |
| **Goals** | Velocidad de entrega, reducción de costos |

- **Cloud Native**: enfoque para desarrollar aplicaciones que integra *platforms*, *properties* y *practices*.
- **CNCF**: Cloud Native Computing Foundation. Definición: tecnologías que permiten construir y ejecutar apps escalables en entornos dinámicos (nube pública, privada, híbrida); ejemplos: contenedores, service mesh, microservicios, infraestructura inmutable, APIs declarativas.
- **NIST** (SP 800-145): National Institute of Standards and Technology; define el cloud computing con 5 características esenciales, 3 modelos de servicio (IaaS, PaaS, SaaS) y 4 de despliegue.

## Características esenciales (NIST)

| Característica | Idea |
|---|---|
| On-demand self-service | El cliente aprovisiona recursos solo, sin intervención humana del proveedor |
| Broad network access | Acceso por red con mecanismos estándar desde cualquier dispositivo |
| Resource pooling | Recursos compartidos entre clientes (multi-tenant), asignados dinámicamente; independencia de ubicación |
| Rapid elasticity | Escalar hacia afuera y hacia adentro según demanda; parece ilimitado |
| Measured service | Uso medido y facturado (pago por uso) |

## Pilares Cloud Native (Microsoft, *Architecting Cloud Native Apps*)
The cloud · Modern design (Twelve-Factor) · Microservices · Containers · Backing services · Automation (IaC, CI/CD).

## Elasticidad
Los recursos se aprovisionan y liberan dinámicamente según la demanda.

## Modelos de despliegue

| Modelo | Descripción |
|---|---|
| Private cloud | Usada por una sola organización |
| Public cloud | Ofrecida por un proveedor: AWS, Azure, Google Cloud |
| Community cloud | Compartida por organizaciones con intereses comunes |
| Hybrid cloud | Combinación de dos o más (p. ej. *cloud bursting*: desbordar carga a la pública) |

## Modelos de servicio
De mayor a menor control del cliente:

| Modelo | El cliente… | Ejemplo |
|---|---|---|
| **IaaS** | Controla y aprovisiona los recursos (VM, red, almacenamiento) | AWS EC2 |
| **CaaS** | No controla la infraestructura; aprovisiona y gestiona contenedores | Kubernetes gestionado |
| **PaaS** | Recibe infraestructura, herramientas y una API para construir y desplegar apps | Cloud Foundry |
| **FaaS** | Solo escribe lógica de negocio (funciones); serverless, cobro por tiempo de ejecución | AWS Lambda |
| **SaaS** | Solo accede a la aplicación | Gmail |
