# 🏢 Franchise Management API

API RESTful reactiva para gestionar **Franquicias**, **Sucursales** y **Productos**, construida con **Spring Boot 3**, **WebFlux** y **R2DBC**.

---

## 📋 Requisitos Previos

- **Docker** & **Docker Compose** (v2+)
- **Java 17+** (solo si deseas compilar sin Docker)
- **Maven 3.9+** (solo si deseas compilar sin Docker)
- **Terraform 1.0+** (solo para despliegue en AWS)

---

## 🚀 Levantar el Proyecto con Docker Compose

```bash
# Clonar el repositorio
git clone https://github.com/<tu-usuario>/FranquiciasPruebaTecnica.git
cd FranquiciasPruebaTecnica

# Levantar servicios (PostgreSQL + API)
docker-compose up --build

# La API estará disponible en http://localhost:8080
```

Para detener los servicios:
```bash
docker-compose down

# Para eliminar también los datos de PostgreSQL:
docker-compose down -v
```

---

## 📡 Endpoints y Ejemplos cURL

### 1. Crear Franquicia
```bash
curl -X POST http://localhost:8080/api/v1/franchises \
  -H "Content-Type: application/json" \
  -d '{"name": "McDonald'\''s"}'
```

### 2. Agregar Sucursal a Franquicia
```bash
curl -X POST http://localhost:8080/api/v1/franchises/1/branches \
  -H "Content-Type: application/json" \
  -d '{"name": "Sucursal Centro"}'
```

### 3. Agregar Producto a Sucursal
```bash
curl -X POST http://localhost:8080/api/v1/branches/1/products \
  -H "Content-Type: application/json" \
  -d '{"name": "Big Mac", "stock": 150}'
```

### 4. Eliminar Producto de Sucursal
```bash
curl -X DELETE http://localhost:8080/api/v1/branches/1/products/1
```

### 5. Modificar Stock de Producto
```bash
curl -X PATCH http://localhost:8080/api/v1/products/1/stock \
  -H "Content-Type: application/json" \
  -d '{"stock": 200}'
```

### 6. Producto con Más Stock por Sucursal (de una Franquicia)
```bash
curl -X GET http://localhost:8080/api/v1/franchises/1/max-stock-products
```

Respuesta esperada:
```json
[
  {
    "productId": 1,
    "productName": "Big Mac",
    "stock": 200,
    "branchId": 1,
    "branchName": "Sucursal Centro"
  },
  {
    "productId": 3,
    "productName": "McFlurry",
    "stock": 300,
    "branchId": 2,
    "branchName": "Sucursal Norte"
  }
]
```

### 7. Actualizar Nombre de Franquicia
```bash
curl -X PATCH http://localhost:8080/api/v1/franchises/1/name \
  -H "Content-Type: application/json" \
  -d '{"name": "McDonald'\''s Corp"}'
```

### 8. Actualizar Nombre de Sucursal
```bash
curl -X PATCH http://localhost:8080/api/v1/branches/1/name \
  -H "Content-Type: application/json" \
  -d '{"name": "Sucursal Centro Histórico"}'
```

### 9. Actualizar Nombre de Producto
```bash
curl -X PATCH http://localhost:8080/api/v1/products/1/name \
  -H "Content-Type: application/json" \
  -d '{"name": "Big Mac Doble"}'
```

---

## 🏗️ Arquitectura Reactiva

```
Cliente HTTP
    ↓
┌──────────────────────────────────────────┐
│  Spring WebFlux (Netty - Non-blocking)   │
│  ┌────────────┐                          │
│  │ Controller │  ← Mono<T> / Flux<T>    │
│  └─────┬──────┘                          │
│        ↓                                 │
│  ┌─────┴──────┐                          │
│  │  Service   │  ← Lógica de negocio    │
│  └─────┬──────┘    reactiva              │
│        ↓                                 │
│  ┌─────┴──────┐                          │
│  │ Repository │  ← Spring Data R2DBC    │
│  └─────┬──────┘                          │
│        ↓                                 │
│  ┌─────┴──────┐                          │
│  │  R2DBC     │  ← Driver reactivo      │
│  │  Driver    │    PostgreSQL            │
│  └────────────┘                          │
└──────────────────────────────────────────┘
    ↓
PostgreSQL
```

### ¿Por qué Reactivo?

| Aspecto | Servlet Tradicional | WebFlux Reactivo |
|---------|-------------------|------------------|
| **Threads** | 1 thread por request | Event loop (pocos threads) |
| **I/O** | Blocking | Non-blocking |
| **Escalabilidad** | Limitada por thread pool | Alta concurrencia con pocos recursos |
| **Backpressure** | No soportado | Nativo (Reactive Streams) |

- **`Mono<T>`**: Emite 0 o 1 elemento (operaciones CRUD individuales).
- **`Flux<T>`**: Emite 0 a N elementos (listas, streams).
- **R2DBC**: Driver reactivo para PostgreSQL que no bloquea threads durante queries.
- **Netty**: Servidor HTTP non-blocking (reemplaza a Tomcat).

---

## 🔧 Infraestructura (Terraform)

Para desplegar los recursos en AWS:

```bash
cd terraform

# Inicializar Terraform
terraform init

# Ver el plan de ejecución
terraform plan -var="db_password=tu_password_seguro"

# Aplicar la infraestructura
terraform apply -var="db_password=tu_password_seguro"
```

Recursos aprovisionados:
- **AWS ECR**: Repositorio para la imagen Docker.
- **AWS RDS**: Instancia PostgreSQL 15 (db.t3.micro).
- **Security Group**: Reglas de acceso al puerto 5432.


## 📁 Estructura del Proyecto

```
FranquiciasPruebaTecnica/
├── pom.xml                          # Dependencias Maven
├── Dockerfile                       # Multi-stage build
├── docker-compose.yml               # PostgreSQL + App
├── .gitignore
├── README.md
├── terraform/
│   └── main.tf                      # AWS RDS + ECR
└── src/main/
    ├── java/com/franchise/api/
    │   ├── FranchiseApiApplication.java
    │   ├── controller/
    │   │   ├── FranchiseController.java
    │   │   ├── BranchController.java
    │   │   └── ProductController.java
    │   ├── service/
    │   │   ├── FranchiseService.java
    │   │   ├── BranchService.java
    │   │   └── ProductService.java
    │   ├── repository/
    │   │   ├── FranchiseRepository.java
    │   │   ├── BranchRepository.java
    │   │   └── ProductRepository.java
    │   ├── entity/
    │   │   ├── Franchise.java
    │   │   ├── Branch.java
    │   │   └── Product.java
    │   ├── dto/
    │   │   ├── FranchiseRequest.java
    │   │   ├── BranchRequest.java
    │   │   ├── ProductRequest.java
    │   │   ├── StockUpdateRequest.java
    │   │   ├── NameUpdateRequest.java
    │   │   └── MaxStockProductResponse.java
    │   └── exception/
    │       ├── ResourceNotFoundException.java
    │       └── GlobalExceptionHandler.java
    └── resources/
        ├── application.yml
        └── schema.sql
```

---

## 📝 Licencia

Este proyecto fue desarrollado como prueba técnica.
