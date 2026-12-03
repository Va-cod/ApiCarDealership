# API Car Dealership (Concesionario de Carros)

API REST para gestionar **marcas de carros** (`brands`) y **carros** (`cars`) de un concesionario, desarrollada con **Spring Boot 4.2**, **Java 21**, **PostgreSQL 16** y **Docker**.

## Tecnologías

- Java 21 + Spring Boot 4.2 (Web MVC, Data JPA, Validation, Actuator)
- PostgreSQL 16
- Docker & Docker Compose

## Ejecutar con Docker Compose

1. (Opcional) Crea un archivo `.env` a partir de `.env.example` si deseas personalizar puertos o credenciales:

```bash
cp .env.example .env
```

2. Levanta PostgreSQL y la API:

```bash
docker compose up --build -d
```

3. Verifica que la API esté lista:

```bash
curl http://localhost:8080/actuator/health
```

4. Para detener los servicios:

```bash
docker compose down
```

*(Usa `docker compose down -v` si también deseas eliminar el volumen de datos de PostgreSQL).*

## Ejecutar en modo local (con PostgreSQL en Docker)

Si prefieres ejecutar la aplicación desde IntelliJ o Maven y solo levantar PostgreSQL en Docker:

```bash
docker compose up -d postgres
./mvnw spring-boot:run
```

## Endpoints de la API

### Marcas (`/api/v1/brands`)

| Método | Ruta | Descripción |
|--------|------|-------------|
| `GET` | `/api/v1/brands` | Listar marcas (filtros opcionales: `name`, `country`) |
| `GET` | `/api/v1/brands/{id}` | Obtener una marca por ID |
| `GET` | `/api/v1/brands/{id}/cars` | Listar todos los carros de una marca |
| `POST` | `/api/v1/brands` | Crear una marca |
| `PUT` | `/api/v1/brands/{id}` | Actualizar una marca |
| `DELETE` | `/api/v1/brands/{id}` | Eliminar una marca (bloqueado si tiene carros asociados) |

### Carros (`/api/v1/cars`)

| Método | Ruta | Descripción |
|--------|------|-------------|
| `GET` | `/api/v1/cars` | Listar carros (filtros: `brandId`, `status`, `fuelType`, `transmission`, `year`, `minPrice`, `maxPrice`, `model`) |
| `GET` | `/api/v1/cars/{id}` | Obtener un carro por ID |
| `POST` | `/api/v1/cars` | Registrar un carro |
| `PUT` | `/api/v1/cars/{id}` | Actualizar un carro |
| `PATCH` | `/api/v1/cars/{id}/status` | Cambiar únicamente el estado (`AVAILABLE`, `RESERVED`, `SOLD`) |
| `DELETE` | `/api/v1/cars/{id}` | Eliminar un carro |

### Valores permitidos de enumeraciones

- **`fuelType`**: `GASOLINE`, `DIESEL`, `ELECTRIC`, `HYBRID`, `PLUG_IN_HYBRID`
- **`transmission`**: `MANUAL`, `AUTOMATIC`, `CVT`, `SEMI_AUTOMATIC`
- **`status`**: `AVAILABLE`, `RESERVED`, `SOLD`

## Ejemplos con `curl`

### Crear una marca

```bash
curl -X POST http://localhost:8080/api/v1/brands \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Toyota",
    "country": "Japón",
    "foundedYear": 1937
  }'
```

### Crear un carro

```bash
curl -X POST http://localhost:8080/api/v1/cars \
  -H "Content-Type: application/json" \
  -d '{
    "model": "Corolla Cross",
    "year": 2025,
    "color": "Blanco Perla",
    "vin": "JTDBU4EE9A9123456",
    "price": 32500.00,
    "mileage": 0,
    "fuelType": "HYBRID",
    "transmission": "CVT",
    "status": "AVAILABLE",
    "brandId": 1
  }'
```

### Cambiar estado de un carro

```bash
curl -X PATCH http://localhost:8080/api/v1/cars/1/status \
  -H "Content-Type: application/json" \
  -d '{
    "status": "SOLD"
  }'
```

### Filtrar carros

```bash
curl "http://localhost:8080/api/v1/cars?brandId=1&status=AVAILABLE&minPrice=20000&maxPrice=40000"
```

## Pruebas automatizadas

```bash
./mvnw test
```
