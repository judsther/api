# API RESTful de Productos (Spring Boot)

Este proyecto implementa una **API RESTful** para gestionar productos, construida con **Java 17**, **Spring Boot 3**, **Spring Data JPA**, **H2** y **Swagger UI**.

---
## Nombre
Judith Arévalo

## 1) Introducción

- **Problema que resuelve**: permitir a aplicaciones cliente (web o móviles) administrar un catálogo de productos mediante operaciones **CRUD** y **búsqueda con filtros**.
- **Dominio**: comercio electrónico / inventario.

---

## 2) Descripción del Diseño

### 2.1 Diagrama de Arquitectura (MVC)

```mermaid
flowchart LR
    A[Cliente (HTTP/JSON)] --> B[Controller]
    B --> C[Service]
    C --> D[Repository]
    D --> E[(Base de Datos)]
    B -->|Respuestas JSON| A
```

- **Controller**: expone endpoints REST y valida/transforma datos.
- **Service**: orquesta reglas y llamadas al repositorio.
- **Repository (Spring Data JPA)**: persistencia sin escribir SQL manual.
- **Vista**: respuestas **JSON**.
- **Modelo**: entidad `Producto` mapeada con JPA.

### 2.2 Modelo de Datos

**Entidad:** `Producto` (tabla `productos`)

| Campo        | Tipo              | Restricciones                     | Descripción                           |
|--------------|-------------------|-----------------------------------|---------------------------------------|
| id           | BIGINT (PK)       | auto-increment                    | Identificador único                   |
| nombre       | VARCHAR           | not null                          | Nombre del producto                   |
| descripcion  | VARCHAR(1000)     |                                   | Descripción corta                     |
| precio       | DECIMAL(15,2)     | not null, >= 0                    | Precio unitario                       |
| stock        | INT               | not null, >= 0                    | Cantidad disponible                   |
| categoria    | VARCHAR           | not null                          | Categoría (texto libre)               |
| created_at   | TIMESTAMP         | not null                          | Fecha de creación                     |
| updated_at   | TIMESTAMP         | not null                          | Fecha de última actualización         |

---

## 3) Documentación de Endpoints

Base URL: `http://localhost:8080`

> También disponible **Swagger UI** en: `/swagger-ui.html` y especificación OpenAPI en: `/api-docs`.

### 3.1 Listar/Buscar productos (con filtros y paginación)

- **Endpoint**: `/api/productos`
- **Método HTTP**: `GET`
- **Descripción**: Lista productos, permitiendo filtrar y paginar.
- **Parámetros de consulta**:
  - `nombre` *(opcional)*: filtra por coincidencia parcial (contiene).
  - `categoria` *(opcional)*: filtra por igualdad.
  - `minPrecio` *(opcional)*: filtra por precio mínimo.
  - `maxPrecio` *(opcional)*: filtra por precio máximo.
  - `page` *(opcional)*: número de página (0 por defecto).
  - `size` *(opcional)*: tamaño de página (20 por defecto).
  - `sort` *(opcional)*: e.g. `precio,asc` o `nombre,desc`.
- **Códigos de Respuesta**: `200 OK`
- **Ejemplo (curl)**:

```bash
curl "http://localhost:8080/api/productos?nombre=lap&minPrecio=500&maxPrecio=1500&sort=precio,asc&page=0&size=5"
```

**Respuesta (200)** (resumen de Page):
```json
{
  "content": [
    {"id":1,"nombre":"Laptop Pro 14","descripcion":"Ultrabook...","precio":1299.99,"stock":10,"categoria":"Tecnologia","createdAt":"...","updatedAt":"..."}
  ],
  "pageable": {"sort":{"sorted":true,"unsorted":false,"empty":false},"pageNumber":0,"pageSize":5, ...},
  "totalElements": 1,
  "totalPages": 1,
  "last": true,
  "size": 5,
  "number": 0,
  "sort": {"sorted": true, "unsorted": false, "empty": false},
  "first": true,
  "numberOfElements": 1,
  "empty": false
}
```

---

### 3.2 Obtener producto por ID

- **Endpoint**: `/api/productos/{id}`
- **Método HTTP**: `GET`
- **Parámetros de ruta**:
  - `id` *(requerido)*: identificador del producto.
- **Códigos de Respuesta**: `200 OK`, `404 Not Found`
- **Ejemplo**:

```bash
curl http://localhost:8080/api/productos/1
```

**Respuesta (200)**:
```json
{"id":1,"nombre":"Laptop Pro 14","descripcion":"Ultrabook...","precio":1299.99,"stock":10,"categoria":"Tecnologia","createdAt":"...","updatedAt":"..."}
```

---

### 3.3 Crear producto

- **Endpoint**: `/api/productos`
- **Método HTTP**: `POST`
- **Cuerpo (JSON)**:
```json
{
  "nombre": "Teclado Mecánico 60%",
  "descripcion": "Switches rojos, cable USB-C",
  "precio": 59.99,
  "stock": 100,
  "categoria": "Perifericos"
}
```
- **Códigos de Respuesta**: `201 Created` (con **Location** hacia `/api/productos/{id}`), `400 Bad Request`
- **Ejemplo**:

```bash
curl -X POST http://localhost:8080/api/productos   -H "Content-Type: application/json"   -d '{"nombre":"Teclado Mecánico 60%","descripcion":"Switches rojos, cable USB-C","precio":59.99,"stock":100,"categoria":"Perifericos"}'
```

**Respuesta (201)**:
```json
{"id":4,"nombre":"Teclado Mecánico 60%","descripcion":"Switches rojos, cable USB-C","precio":59.99,"stock":100,"categoria":"Perifericos","createdAt":"...","updatedAt":"..."}
```

---

### 3.4 Actualizar producto

- **Endpoint**: `/api/productos/{id}`
- **Método HTTP**: `PUT`
- **Parámetros de ruta**: `id` *(requerido)*
- **Cuerpo (JSON)**:
```json
{
  "nombre": "Teclado Mecánico 60% (RGB)",
  "descripcion": "Switches rojos, RGB per-key",
  "precio": 69.99,
  "stock": 120,
  "categoria": "Perifericos"
}
```
- **Códigos de Respuesta**: `200 OK`, `400 Bad Request`, `404 Not Found`
- **Ejemplo**:

```bash
curl -X PUT http://localhost:8080/api/productos/4   -H "Content-Type: application/json"   -d '{"nombre":"Teclado Mecánico 60% (RGB)","descripcion":"Switches rojos, RGB per-key","precio":69.99,"stock":120,"categoria":"Perifericos"}'
```

**Respuesta (200)**: JSON del producto actualizado.

---

### 3.5 Eliminar producto

- **Endpoint**: `/api/productos/{id}`
- **Método HTTP**: `DELETE`
- **Parámetros de ruta**: `id` *(requerido)*
- **Códigos de Respuesta**: `204 No Content`, `404 Not Found`
- **Ejemplo**:

```bash
curl -X DELETE http://localhost:8080/api/productos/4
```

---

## 4) Instrucciones de Configuración y Ejecución

### 4.1 Requisitos previos

- **JDK 17** (o superior compatible con Spring Boot 3)
- **Maven 3.8+** (recomendado 3.9+)

### 4.2 Compilar y ejecutar

```bash
# En la carpeta del proyecto
mvn clean install
mvn spring-boot:run
```

- La API quedará disponible en `http://localhost:8080`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **H2 Console**: `http://localhost:8080/h2-console`  
  - JDBC URL: `jdbc:h2:mem:productosdb`  
  - User: `sa` / Password: *(vacío)*

### 4.3 Configuración de Base de Datos

**Por defecto** se usa **H2 en memoria** (no requiere instalar nada). Las tablas se generan automáticamente a partir de la entidad `Producto` (`spring.jpa.hibernate.ddl-auto=update`).

#### Cambiar a MySQL (opcional)

En `src/main/resources/application.properties` sustituye por:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/productosdb?useSSL=false&serverTimezone=UTC
spring.datasource.username=tu_usuario
spring.datasource.password=tu_password
spring.datasource.driverClassName=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
```

Agrega al `pom.xml` la dependencia del conector MySQL si la usas:

```xml
<dependency>
  <groupId>mysql</groupId>
  <artifactId>mysql-connector-j</artifactId>
  <scope>runtime</scope>
</dependency>
```

#### Cambiar a PostgreSQL (opcional)

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/productosdb
spring.datasource.username=tu_usuario
spring.datasource.password=tu_password
spring.datasource.driverClassName=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

Y en `pom.xml`:

```xml
<dependency>
  <groupId>org.postgresql</groupId>
  <artifactId>postgresql</artifactId>
  <scope>runtime</scope>
</dependency>
```

---

## 5) Notas

- Validaciones con **Jakarta Validation** (por ejemplo, `@NotBlank`, `@DecimalMin`).
- Manejo de errores consistente con `ApiExceptionHandler` (400/404/500).
- CORS abierto con `@CrossOrigin(origins="*")` (ajusta para producción).
- Datos de ejemplo en `data.sql` se cargan al arrancar.

---

## 6) Postman / Swagger

- Importa la especificación desde `http://localhost:8080/api-docs` en Postman para probar rápidamente.
- Con Swagger UI puedes probar cada endpoint desde el navegador.

---
