# LogiTrack: documento explicativo

1. [Descripción de la arquitectura](#1-descripción-de-la-arquitectura)
2. [Diagrama de clases](#2-diagrama-de-clases)
3. [Modelo de base de datos](#3-modelo-de-base-de-datos)
4. [Movimientos de inventario](#4-movimientos-de-inventario)
5. [Auditoría automática](#5-auditoría-automática)
6. [Seguridad con JWT: ejemplo de token y uso](#6-seguridad-con-jwt-ejemplo-de-token-y-uso)
7. [Manejo de errores](#7-manejo-de-errores)

---

## 1. Descripción de la arquitectura

El backend usa una **arquitectura en capas**. Cada capa tiene una sola responsabilidad y solo habla con la capa de abajo:

```mermaid
flowchart TD
    FE["Frontend HTML/CSS/JS<br/>(o Swagger / Postman)"] -->|"HTTP + JSON<br/>Authorization: Bearer token"| SEC

    subgraph Backend Spring Boot
        SEC["security/<br/>JwtFilter + SecurityConfig<br/>¿token valido? ¿rol permitido?"] --> CTRL
        CTRL["controller/<br/>recibe la peticion y valida el DTO (@Valid)"] --> SRV
        SRV["service/ + service/impl/<br/>reglas del negocio (@Transactional)"] --> MAP
        SRV --> REPO
        MAP["mapper/<br/>entidad ⇄ DTO"]
        REPO["repository/<br/>JpaRepository + consultas"] --> JPA
        JPA["model/ (entidades JPA)"] -.->|"@EntityListeners"| AUD["audit/<br/>AuditoriaListener"]
        EXC["exception/<br/>GlobalExceptionHandler"]
    end

    JPA --> DB[("MySQL<br/>logitrack")]
    AUD -->|"guarda INSERT / UPDATE / DELETE"| DB
    CTRL -. "si algo falla" .-> EXC
```

| Paquete | Responsabilidad |
|---|---|
| `controller` | Expone los endpoints REST. No tiene lógica: valida el DTO con `@Valid` y llama al servicio. |
| `service` / `service/impl` | La interfaz define *qué* se puede hacer; la implementación tiene la lógica (stock, capacidad, permisos). |
| `repository` | Acceso a datos con Spring Data JPA: métodos derivados (`findByStockLessThan`, `findByFechaBetween`) y `@Query` JPQL para los reportes. |
| `model` | Entidades JPA (tablas) y enums (`Rol`, `TipoMovimiento`, `TipoOperacion`). |
| `dto/request`, `dto/response` | Records que entran y salen de la API. La API nunca devuelve entidades directamente. |
| `mapper` | Convierte entidades ⇄ DTOs. |
| `auth` | Login y registro. |
| `security` | `JwtService` (crear y validar tokens), `JwtFilter` (lee el token en cada petición), `SecurityConfig` (rutas y roles), respuestas JSON 401/403. |
| `audit` | `AuditoriaListener` + `EntidadAuditable`: auditoría automática. |
| `config` | `OpenApiConfig` (Swagger con botón Authorize). |
| `exception` | `GlobalExceptionHandler` (`@RestControllerAdvice`) y `ErrorResponse`. |

**Flujo de una petición** (ejemplo `POST /movimientos`):
1. `JwtFilter` lee el header `Authorization`, valida la firma y la expiración del token, y registra al usuario con su rol.
2. `SecurityConfig` revisa que la ruta permita ese rol.
3. `MovimientoController` valida el JSON con `@Valid` (tipo obligatorio, cantidades ≥ 1...).
4. `MovimientoServiceImpl` valida las reglas: bodegas según el tipo, stock disponible y capacidad. Luego mueve el stock y guarda todo en una sola transacción.
5. Al guardar, JPA llama al `AuditoriaListener`, que registra la auditoría.
6. El mapper arma el `MovimientoResponseDto` y el controlador responde `201 Created`.

---

## 2. Diagrama de clases

```mermaid
classDiagram
    direction LR

    class EntidadAuditable {
        <<abstract>>
        -Map estadoAnterior
        +getId() Long
        +datosAuditoria() Map
    }

    class Usuario {
        -Long id
        -String username
        -String password
        -Rol rol
    }

    class Bodega {
        -Long id
        -String nombre
        -String ubicacion
        -Integer capacidad
        -String encargado
    }

    class Producto {
        -Long id
        -String nombre
        -String categoria
        -Integer stock
        -BigDecimal precio
    }

    class BodegaProducto {
        -Long id
        -Integer cantidad
    }

    class Movimiento {
        -Long id
        -LocalDateTime fecha
        -TipoMovimiento tipo
        +agregarDetalle(DetalleMovimiento)
    }

    class DetalleMovimiento {
        -Long id
        -Integer cantidad
    }

    class Auditoria {
        -Long id
        -TipoOperacion operacion
        -LocalDateTime fecha
        -String usuario
        -String entidad
        -Long entidadId
        -String valoresAnteriores
        -String valoresNuevos
    }

    class AuditoriaListener {
        +alCargar(EntidadAuditable)
        +alInsertar(EntidadAuditable)
        +alActualizar(EntidadAuditable)
        +alEliminar(EntidadAuditable)
    }

    class Rol {
        <<enumeration>>
        ADMIN
        EMPLEADO
    }
    class TipoMovimiento {
        <<enumeration>>
        ENTRADA
        SALIDA
        TRANSFERENCIA
    }
    class TipoOperacion {
        <<enumeration>>
        INSERT
        UPDATE
        DELETE
    }

    EntidadAuditable <|-- Bodega
    EntidadAuditable <|-- Producto
    EntidadAuditable <|-- Movimiento

    Usuario "1" <-- "*" Movimiento : responsable
    Bodega "0..1" <-- "*" Movimiento : origen
    Bodega "0..1" <-- "*" Movimiento : destino
    Movimiento "1" *-- "1..*" DetalleMovimiento : detalles
    Producto "1" <-- "*" DetalleMovimiento
    Bodega "1" <-- "*" BodegaProducto
    Producto "1" <-- "*" BodegaProducto

    Usuario ..> Rol
    Movimiento ..> TipoMovimiento
    Auditoria ..> TipoOperacion
    AuditoriaListener ..> EntidadAuditable : escucha
    AuditoriaListener ..> Auditoria : crea
```

**Capas de servicio** (cada una con su interfaz y su implementación en `impl/`):

```mermaid
classDiagram
    direction LR
    class BodegaController
    class ProductoController
    class MovimientoController
    class AuditoriaController
    class ReporteController
    class AuthController

    class BodegaService { <<interface>> }
    class ProductoService { <<interface>> }
    class MovimientoService { <<interface>> }
    class AuditoriaService { <<interface>> }
    class ReporteService { <<interface>> }
    class UsuarioService { <<interface>> }

    BodegaController --> BodegaService
    ProductoController --> ProductoService
    MovimientoController --> MovimientoService
    AuditoriaController --> AuditoriaService
    ReporteController --> ReporteService
    AuthController --> UsuarioService

    BodegaService <|.. BodegaServiceImpl
    ProductoService <|.. ProductoServiceImpl
    MovimientoService <|.. MovimientoServiceImpl
    AuditoriaService <|.. AuditoriaServiceImpl
    ReporteService <|.. ReporteServiceImpl
    UsuarioService <|.. UsuarioServiceImpl

    UsuarioServiceImpl --> JwtService
```

---

## 3. Modelo de base de datos

```mermaid
erDiagram
    usuario ||--o{ movimiento : "registra"
    bodega ||--o{ movimiento : "origen"
    bodega ||--o{ movimiento : "destino"
    movimiento ||--|{ detalle_movimiento : "tiene"
    producto ||--o{ detalle_movimiento : "se mueve en"
    bodega ||--o{ bodega_producto : "guarda"
    producto ||--o{ bodega_producto : "esta en"

    usuario {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR password "BCrypt"
        VARCHAR rol "ADMIN / EMPLEADO"
    }
    bodega {
        BIGINT id PK
        VARCHAR nombre
        VARCHAR ubicacion
        INT capacidad
        VARCHAR encargado
    }
    producto {
        BIGINT id PK
        VARCHAR nombre
        VARCHAR categoria
        INT stock "total en todas las bodegas"
        DECIMAL precio
    }
    bodega_producto {
        BIGINT id PK
        BIGINT bodega_id FK
        BIGINT producto_id FK
        INT cantidad
    }
    movimiento {
        BIGINT id PK
        DATETIME fecha
        VARCHAR tipo
        BIGINT usuario_id FK
        BIGINT bodega_origen_id FK "NULL en ENTRADA"
        BIGINT bodega_destino_id FK "NULL en SALIDA"
    }
    detalle_movimiento {
        BIGINT id PK
        BIGINT movimiento_id FK
        BIGINT producto_id FK
        INT cantidad
    }
    auditoria {
        BIGINT id PK
        VARCHAR operacion
        DATETIME fecha
        VARCHAR usuario
        VARCHAR entidad
        BIGINT entidad_id
        TEXT valores_anteriores "JSON"
        TEXT valores_nuevos "JSON"
    }
```

**¿Por qué existe `bodega_producto`?** El enunciado pide el *stock total por bodega* y *transferencias entre bodegas*. Para eso hay que saber cuántas unidades de cada producto hay en cada bodega. `producto.stock` guarda el total de todas las bodegas, y `bodega_producto` guarda el detalle por bodega.

---

## 4. Movimientos de inventario

| Tipo | Bodega origen | Bodega destino | Efecto en `bodega_producto` | Efecto en `producto.stock` |
|---|:---:|:---:|---|---|
| ENTRADA | — | obligatoria | + cantidad en destino | + cantidad |
| SALIDA | obligatoria | — | − cantidad en origen | − cantidad |
| TRANSFERENCIA | obligatoria | obligatoria (distinta) | − en origen, + en destino | sin cambio |

El método `registrar` del servicio está marcado con `@Transactional`. Si un producto del movimiento falla (por ejemplo, no hay stock), **se deshace todo**: no queda un movimiento a medias.

Además valida:
- que no se saque más de lo que hay en la bodega de origen;
- que la bodega de destino no pase de su capacidad;
- que no se repita el mismo producto dentro de un movimiento.

El usuario responsable **no se envía en el JSON**: se toma del token (`UsuarioActual.username()`). Así nadie puede registrar un movimiento a nombre de otro.

---

## 5. Auditoría automática

Se implementó con **Listeners de JPA** (`@EntityListeners`), la primera opción del enunciado.

```java
@Entity
@EntityListeners(AuditoriaListener.class)   // ← así se activa la auditoría
public class Producto extends EntidadAuditable { ... }
```

`AuditoriaListener` tiene métodos que **JPA llama por su cuenta** en cada momento del ciclo de vida de la entidad:

| Anotación | Cuándo la llama JPA | Qué hace |
|---|---|---|
| `@PostLoad` | al leer la entidad de la BD | guarda una copia de los valores actuales (el "antes") |
| `@PostPersist` | después de un INSERT | audita `INSERT` con los valores nuevos |
| `@PostUpdate` | después de un UPDATE | audita `UPDATE` con valores anteriores y nuevos |
| `@PostRemove` | después de un DELETE | audita `DELETE` con los valores que tenía |

- **Entidades auditadas:** `Bodega`, `Producto` y `Movimiento`. Cuando un movimiento cambia el stock de un producto, también queda un `UPDATE` de `Producto` con el stock anterior y el nuevo.
- **Usuario:** se toma del token del usuario logueado.
- **Valores:** se guardan en JSON (`{"id":2,"nombre":"Monitor Samsung 24","stock":30,...}`).
- **Transacción aparte (`REQUIRES_NEW`):** el listener se ejecuta mientras JPA guarda la otra entidad, por eso la auditoría se guarda en su propia transacción.
- Los servicios **no llaman a la auditoría**: es automática. Si mañana se agrega otra entidad, basta con ponerle `@EntityListeners(AuditoriaListener.class)` y extender `EntidadAuditable`.

Ejemplo de un registro (`GET /auditorias?operacion=UPDATE`):

```json
{
  "id": 3,
  "operacion": "UPDATE",
  "fecha": "2026-11-15T12:00:00",
  "usuario": "admin",
  "entidad": "Producto",
  "entidadId": 2,
  "valoresAnteriores": "{\"id\":2,\"nombre\":\"Monitor Samsung 24\",\"categoria\":\"Tecnologia\",\"stock\":30,\"precio\":620000.00}",
  "valoresNuevos": "{\"id\":2,\"nombre\":\"Monitor Samsung 24\",\"categoria\":\"Tecnologia\",\"stock\":30,\"precio\":650000.00}"
}
```

---

## 6. Seguridad con JWT: ejemplo de token y uso

### Flujo

```mermaid
sequenceDiagram
    participant C as Cliente (frontend / Swagger)
    participant A as AuthController
    participant F as JwtFilter
    participant S as SecurityConfig
    participant API as BodegaController

    C->>A: POST /auth/login {username, password}
    A->>A: busca el usuario y compara la contraseña con BCrypt
    A-->>C: 200 {token, rol}
    Note over C: guarda el token (localStorage)

    C->>F: GET /bodegas<br/>Authorization: Bearer eyJ...
    F->>F: valida firma y expiración<br/>usuario = admin, rol = ROLE_ADMIN
    F->>S: ¿la ruta permite ese rol?
    S->>API: sí
    API-->>C: 200 [bodegas]

    C->>F: DELETE /bodegas/1 (token de EMPLEADO)
    F->>S: ¿la ruta permite ROLE_EMPLEADO?
    S-->>C: 403 {"errorCode":"FORBIDDEN"}
```

### Ejemplo de token real

Respuesta de `POST /auth/login` con `admin / admin123`:

```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsInJvbCI6IkFETUlOIiwiaWF0IjoxNzk2NjE3NDg3LCJleHAiOjE3OTY2MjEwODd9.JmH2ZBL0g4slPjprReJCnQJLnXuMUb96LkkfDG7j4sM
```

Tiene tres partes separadas por puntos: **header.payload.firma**.

| Parte | Contenido decodificado (Base64) |
|---|---|
| Header | `{"alg":"HS256"}`: algoritmo de firma |
| Payload | `{"sub":"admin","rol":"ADMIN","iat":1796617487,"exp":1796621087}` |
| Firma | HMAC-SHA256 de `header.payload` con la clave secreta `JWT_SECRET` |

- `sub`: usuario
- `rol`: rol (lo usa el `JwtFilter` para dar `ROLE_ADMIN` o `ROLE_EMPLEADO`)
- `iat`: fecha de creación (segundos desde 1970)
- `exp`: fecha de vencimiento (60 minutos después)

El payload **se puede leer** (solo está en Base64; por eso nunca lleva la contraseña), pero **no se puede modificar**. Si alguien cambia `"rol":"EMPLEADO"` por `"rol":"ADMIN"`, la firma deja de coincidir y el backend responde **401**.

### Cómo usarlo

**En Swagger:** `POST /auth/login` → copiar el `token` → botón **Authorize** → pegar el token → probar cualquier endpoint.

**En Postman o curl:**
```bash
curl http://localhost:8080/bodegas -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

**En el frontend** (`js/api.js`):
```js
headers["Authorization"] = "Bearer " + localStorage.getItem("token");
```

### Rutas y roles (`SecurityConfig`)

| Ruta | Acceso |
|---|---|
| `/auth/login`, `/auth/register`, Swagger | libre |
| `GET /bodegas/**`, `GET /productos/**`, `/movimientos/**`, `/reportes/**` | cualquier usuario autenticado |
| `POST/PUT/DELETE /bodegas/**` y `/productos/**` | solo ADMIN |
| `/auditorias/**` | solo ADMIN |

Las contraseñas se guardan cifradas con **BCrypt** (no se pueden descifrar, solo comparar).

---

## 7. Manejo de errores

`GlobalExceptionHandler` (`@RestControllerAdvice`) convierte cualquier excepción en una respuesta JSON con el mismo formato:

```json
{ "timestamp": "...", "status": 404, "message": "Bodega con id 99 no encontrada", "errorCode": "RESOURCE_NOT_FOUND" }
```

| Excepción | Código |
|---|---|
| `MethodArgumentNotValidException` (`@NotNull`, `@Size`, `@Min`...) | 400 + lista de campos con error |
| `ReglaNegocioException` (stock insuficiente, bodega llena...) | 400 |
| `HttpMessageNotReadableException` (JSON mal escrito, enum inválido) | 400 |
| `MethodArgumentTypeMismatchException`, `MissingServletRequestParameterException` | 400 |
| `BadCredentialsException` (login fallido) | 401 |
| `AccessDeniedException` | 403 |
| `EntityNotFoundException` | 404 |
| `NoHandlerFoundException` (ruta inexistente) | 404 |
| `Exception` (cualquier otro) | 500 |

Los 401 y 403 de las rutas protegidas ocurren **antes** de llegar al controlador, en el filtro de seguridad. Por eso los responden `JwtAuthenticationEntryPoint` y `JwtAccessDeniedHandler`, con el mismo formato JSON.
