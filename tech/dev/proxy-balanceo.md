# Reverse proxy y balanceo: Caddy y Traefik

| | Caddy | Traefik |
|---|---|---|
| Tipo | Estático: instancias en el `Caddyfile` | Dinámico: instancias desde un provider (Consul, Docker, Kubernetes) |
| Config | `Caddyfile` | `traefik.yml` (estática) + provider (dinámica) |
| Health check | `health_uri` | Del provider (checks de Consul) |

## Caddy
```bash
caddy validate --config Caddyfile
caddy run --config Caddyfile
```
```
{
    auto_https off
}

:9091 {
    log {
        output file /var/log/caddy/access.log
        format console
    }

    handle_path /app-authors* {
        reverse_proxy http://127.0.0.1:8070 http://127.0.0.1:8071 {
            lb_policy round_robin
            health_uri /ping
            health_interval 10s
        }
    }

    handle_path /app-books* {
        reverse_proxy http://127.0.0.1:8080 {
            lb_policy round_robin
            health_uri /ping
            health_interval 10s
        }
    }
}
```
- `handle_path` quita el prefijo: `/app-authors/authors` → `/authors`.
- `lb_policy`: `round_robin`, `random`, `least_conn`, `first`, `ip_hash`…
- Prueba: `curl http://localhost:9091/app-authors/authors`.

## Traefik
```yaml
api:
  insecure: true
  dashboard: true
entryPoints:
  http:
    address: ":7070"
  traefik:
    address: ":8888"
```
- Equivalente por CLI: `traefik --api.insecure=true --api.dashboard=true --entrypoints.http.address=:7070 --entrypoints.traefik.address=:8888`.
- Dashboard: `http://localhost:8888/dashboard/`.
- Ejecutar: `traefik --configFile=traefik.yml`.
