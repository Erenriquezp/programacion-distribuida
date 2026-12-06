# Ubuntu: entorno del laboratorio

## Java
```bash
sudo apt update
sudo apt install openjdk-25-jre-headless   # visto en clase: solo ejecuta
sudo apt install openjdk-25-jdk            # necesario para compilar (javac)
java -version
```

## Docker
- Instalación vía snap (paquete `docker`, también disponible en el Centro de Aplicaciones de Ubuntu).
- **Dockhand**: interfaz web self-hosted para gestionar Docker (repositorio en GitHub).

```bash
sudo snap install docker
docker pull nginx
docker pull postgres
docker image ls
```

## Tomcat
- Ubicación en el laboratorio: `~/servidores/apache-tomcat-11.0.27`.
- Arranque: `cd bin` → `./catalina.sh run` (primer plano) o `./catalina.sh start` (segundo plano).
- Usuario del Manager en `conf/tomcat-users.xml`:
  ```xml
  <role rolename="manager-gui"/>
  <user username="tomcat" password="s3cret" roles="manager-gui"/>
  ```
- Despliegue: `http://localhost:8080` → Manager App → "Archivo WAR a desplegar".

## Caddy (binario)
```bash
chmod +x caddy_linux_amd64
./caddy_linux_amd64 --version            # v2.11.9
./caddy_linux_amd64 validate --config Caddyfile
sudo ./caddy_linux_amd64 run --config <ruta>/deployment/proxy-caddy/Caddyfile
```
- `sudo` porque el log se escribe en `/var/log/caddy/access.log`.

## Traefik (binario)
- Descarga: `https://github.com/traefik/traefik/releases` → `traefik_v3.8.0_linux_amd64.tar.gz`.
```bash
tar xzf traefik_v3.8.0_linux_amd64.tar.gz
./traefik version
sudo ./traefik --configFile=<ruta>/deployment/proxy-traefik/traefik.yml
```
