# 🧩 IBM – API REST CRUD de Personas con Spring Boot 3, H2 y Redis

## 📘 Descripción
Este proyecto es un microservicio **Spring Boot 3** que expone una API REST para gestionar personas mediante un CRUD completo (**CREATE**, **READ**, **UPDATE**, **DELETE**).  
Está diseñado bajo principios de arquitectura limpia y utiliza **H2** como base de datos en memoria y **Redis** como sistema de caché.

Incluye:
- **Java 17**
- **Spring Boot 3**
- **H2 Database** (en memoria, para entorno local o testing)
- **Redis** (para almacenamiento en caché)
- **Swagger OpenAPI** (documentación interactiva)
- **Dockerfile** y **Docker Compose** (para despliegue automatizado)

---

## 🚀 Requisitos previos

Antes de iniciar, asegúrate de tener instalado:

- **Docker Desktop** (Windows / Mac)  
  o
- **Docker Engine + Docker Compose** (Linux)

No es necesario tener **Java** ni **Maven** instalados en tu máquina local:  
todo el entorno se construye dentro de los contenedores.

---

## 🐳 Despliegue con Docker Compose

Desde la raíz del proyecto (donde se encuentra `docker-compose.yml`), ejecuta:

```bash
docker-compose up --build -d
```

Esto levantará los siguientes servicios:

| Servicio     | Imagen                     | Puerto local | Descripción                      |
|---------------|----------------------------|---------------|----------------------------------|
| `app`         | ibm-springboot-redis       | 8085          | API REST de Spring Boot 3        |
| `redis`       | redis:7-alpine             | 6379          | Servidor de caché Redis          |

> 💡 La base de datos **H2** corre dentro del mismo contenedor de la aplicación y no necesita servicio externo.

---

## 🌐 Acceso a los servicios

| Servicio               | URL / Conexión                                                                 | Descripción                            |
|------------------------|---------------------------------------------------------------------------------|----------------------------------------|
| **API REST**           | [http://localhost:8085/IBM](http://localhost:8085/IBM)                         | Endpoint base de la API                |
| **Swagger UI**         | [http://localhost:8085/IBM/swagger-ui.html](http://localhost:8085/IBM/swagger-ui.html) | Documentación interactiva              |
| **H2 Console**         | [http://localhost:8085/IBM/h2-console](http://localhost:8085/IBM/h2-console)   | Consola web de la base de datos H2     |
| **Redis (CLI)**        | `redis-cli -h localhost -p 6379`                                               | Acceso local a Redis                   |
| **Health Check** 🩺     | [http://localhost:8085/IBM/healthz](http://localhost:8085/IBM/healthz)         | Verificación de estado del servicio    |

> El endpoint `/IBM/healthz` devuelve un código **HTTP 200 OK** con un mensaje de confirmación cuando la aplicación se encuentra operativa.

---

## 💾 Acceder a Redis desde tu local

Una vez levantado el stack con `docker-compose`, puedes conectarte a Redis de dos formas:

### 🧭 Opción 1 – Desde tu máquina local
```bash
redis-cli -h localhost -p 6379
```

Ejemplo:
```bash
127.0.0.1:6379> PING
PONG
```

### 🧱 Opción 2 – Desde dentro del contenedor
```bash
docker exec -it redis redis-cli
```

Comandos útiles:
```bash
keys *
get <clave>
ttl <clave>
flushall
```

---

## ⚙️ Configuración de Redis en Spring Boot

El proyecto cuenta con un `CacheConfig` personalizado con:
- TTL (tiempo de vida de caché): **10 minutos**
- Serialización JSON (`GenericJackson2JsonRedisSerializer`)
- Manejo de errores tolerante (`SimpleCacheErrorHandler`)

Ejemplo de uso:
```java
@Cacheable(value = "personas", key = "#documento")
public PersonaResponse obtenerPersona(String documento) { ... }
```

---

## 🧰 Comandos útiles de Docker

```bash
# Ver logs de la aplicación
docker logs -f app

# Ver contenedores activos
docker ps

# Detener el entorno
docker-compose down

# Eliminar contenedores y volúmenes (reset completo)
docker-compose down -v
```

---

## 🧼 Limpieza (opcional)
Si deseas limpiar la caché de Redis:

```bash
docker exec -it redis redis-cli flushall
```

---

## 🧪 Ejecución de pruebas unitarias

Si deseas correr las pruebas (por ejemplo, `PersonaControllerTest`), ejecuta desde tu IDE o desde consola:

```bash
mvn test
```

Los tests utilizan **H2 en memoria**, por lo que no requieren servicios externos activos.

---

## 🧱 Estructura del proyecto

```
ibm/
├── src/
│   ├── main/
│   │   ├── java/com/ibm/domain/person/
│   │   │   ├── controller/         # Controladores REST
│   │   │   ├── model/              # Entidades y DTOs
│   │   │   ├── service/            # Lógica de negocio
│   │   │   └── repository/         # Repositorios JPA
│   │   └── resources/
│   │       ├── application.yml     # Configuración principal
│   │       └── static/             # Recursos estáticos (si aplica)
│   └── test/java/com/ibm/          # Pruebas unitarias y de integración
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

---

## 👷 Cómo contribuir

1. Crea una nueva rama desde `main`:
   ```bash
   git checkout -b feature/nueva-funcionalidad
   ```

2. Realiza tus cambios y asegúrate de que las pruebas pasen:
   ```bash
   mvn clean test
   ```

3. Envía un Pull Request explicando claramente tus cambios.

---

## 📄 Licencia
Proyecto de pruebas de un challenge de **IBM** – Ejemplo educativo de arquitectura de capas en **Spring Boot 3 + Redis + H2**.  
Autor: **Luis Alberto Olivares Peña**
