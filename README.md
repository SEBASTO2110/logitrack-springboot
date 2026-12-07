# LogiTrack – Sistema de gestión de bodegas

Backend en **Spring Boot** para que **LogiTrack S.A.** controle sus bodegas, productos y movimientos de inventario (entradas, salidas y transferencias). Cada cambio queda registrado en una **auditoría automática**, y la API está protegida con **JWT y roles** (ADMIN / EMPLEADO).

Incluye un **frontend básico** en HTML, CSS y JavaScript para probar el login y las consultas principales.

---

## Tecnologías

| Capa | Herramienta |
|---|---|
| Lenguaje | Java 17+ |
| Framework | Spring Boot 4.1 (Web MVC, Data JPA, Validation, Security) |
| Seguridad | Spring Security + JWT (jjwt 0.11.5) + BCrypt |
| Base de datos | MySQL 8 (scripts `schema.sql` y `data.sql`) |
| Documentación | Swagger / OpenAPI 3 (springdoc) |
| Servidor | Tomcat embebido |
| Frontend | HTML + CSS + JavaScript (fetch) |
| Pruebas | JUnit 5 + H2 en memoria |

## Estructura del repositorio

```
logitrack/
├─ backend/                      ← proyecto Spring Boot (se abre en IntelliJ)
│  ├─ pom.xml
│  └─ src/main/
│     ├─ java/com/logitrack/
│     │  ├─ controller/          endpoints REST (solo llaman al servicio)
│     │  ├─ service/             interfaces de los servicios
│     │  │  └─ impl/             lógica del negocio
│     │  ├─ repository/          consultas a la BD (JpaRepository)
│     │  ├─ model/               entidades JPA (+ enums/)
│     │  ├─ dto/request|response records que entran y salen de la API
│     │  ├─ mapper/              conversión entidad ⇄ DTO
│     │  ├─ auth/                /auth/login y /auth/register
│     │  ├─ security/            JWT, filtro, SecurityConfig, respuestas 401/403
│     │  ├─ audit/               auditoría automática (EntityListener)
│     │  ├─ config/              Swagger (OpenApiConfig)
│     │  └─ exception/           @RestControllerAdvice y ErrorResponse
│     └─ resources/
│        ├─ application.properties
│        ├─ schema.sql           crea las tablas
│        └─ data.sql             datos de prueba
├─ frontend/                     ← HTML/CSS/JS (se abre en VS Code con Live Server)
│  ├─ index.html                 login y registro
│  ├─ view/panel.html            panel principal
│  ├─ css/styles.css
│  └─ js/ (api.js, login.js, panel.js)
└─ docs/
   ├─ DOCUMENTACION.md           diagrama de clases, arquitectura, JWT
   └─ capturas/                  capturas de Swagger y pruebas
```

---

## Instalación y ejecución

### 1. Requisitos
- JDK 17 o superior
- MySQL 8 corriendo en `localhost:3306`
- IntelliJ IDEA (backend) y VS Code con la extensión **Live Server** (frontend)

### 2. Base de datos
No hace falta crear nada a mano. Al arrancar, la app:
1. crea la base `logitrack` si no existe (`createDatabaseIfNotExist=true`);
2. ejecuta `schema.sql` (crea las tablas);
3. ejecuta `data.sql` (carga usuarios, bodegas, productos y movimientos de prueba).

Los scripts se pueden volver a ejecutar sin problema: usan `CREATE TABLE IF NOT EXISTS` e `INSERT IGNORE`.

### 3. Variables de entorno
Se configuran en IntelliJ: **Run → Edit Configurations → Environment variables**.

| Variable | Valor por defecto | Para qué sirve |
|---|---|---|
| `DB_HOST` | `localhost` | servidor MySQL |
| `DB_PORT` | `3306` | puerto MySQL |
| `DB_NAME` | `logitrack` | nombre de la base |
| `DB_USER` | `root` | usuario MySQL |
| `DB_PASSWORD` | *(vacío)* | **contraseña de tu MySQL** |
| `JWT_SECRET` | clave de desarrollo | clave para firmar los tokens (mínimo 32 caracteres) |
| `JWT_EXPIRATION_MINUTES` | `60` | duración del token |

Ejemplo: `DB_PASSWORD=mi_clave;JWT_SECRET=una-clave-larga-de-al-menos-32-caracteres`

### 4. Ejecutar el backend
Desde IntelliJ: abrir la carpeta `backend/` y ejecutar `LogitrackApplication`.

O por consola:

```powershell
cd backend
$env:DB_PASSWORD="mi_clave"; .\mvnw.cmd spring-boot:run
```

- API: `http://localhost:8080`
- Swagger: **`http://localhost:8080/swagger-ui.html`**

### 5. Ejecutar el frontend
Abrir la carpeta `frontend/` en VS Code → clic derecho en `index.html` → **Open with Live Server** (`http://127.0.0.1:5500`).
Si el backend corre en otra URL, cambiar `API_URL` en `frontend/js/api.js`.

### 6. Pruebas automáticas
Prueban la API completa (login, roles, CRUD, movimientos, auditoría, reportes y errores) con una base H2 en memoria, **sin necesitar MySQL**:

```powershell
cd backend; .\mvnw.cmd test
```

---

## Usuarios de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `empleado` | `empleado123` | EMPLEADO |

## Permisos por rol

| Acción | ADMIN | EMPLEADO |
|---|:---:|:---:|
| Consultar bodegas, productos, movimientos y reportes | ✅ | ✅ |
| Registrar movimientos (entrada, salida, transferencia) | ✅ | ✅ |
| Crear, editar y eliminar bodegas y productos | ✅ | ❌ 403 |
| Consultar auditorías | ✅ | ❌ 403 |
| Registrar usuarios ADMIN | ✅ | ❌ 403 |

---

## Endpoints

| Método | Ruta | Descripción | Rol |
|---|---|---|---|
| POST | `/auth/register` | Registrar usuario (por defecto EMPLEADO) | libre |
| POST | `/auth/login` | Iniciar sesión, devuelve el token | libre |
| GET | `/bodegas` | Listar bodegas | ambos |
| GET | `/bodegas/{id}` | Buscar bodega | ambos |
| GET | `/bodegas/{id}/inventario` | Productos y cantidades de una bodega | ambos |
| POST / PUT / DELETE | `/bodegas`, `/bodegas/{id}` | Crear / actualizar / eliminar | ADMIN |
| GET | `/productos?categoria=` | Listar productos (filtro opcional) | ambos |
| GET | `/productos/stock-bajo?limite=10` | **Productos con stock < 10** | ambos |
| GET | `/productos/{id}` | Buscar producto | ambos |
| POST / PUT / DELETE | `/productos`, `/productos/{id}` | Crear / actualizar / eliminar | ADMIN |
| POST | `/movimientos` | Registrar ENTRADA, SALIDA o TRANSFERENCIA | ambos |
| GET | `/movimientos?tipo=` | Historial (filtro opcional por tipo) | ambos |
| GET | `/movimientos/rango?inicio=&fin=` | **Movimientos por rango de fechas (BETWEEN)** | ambos |
| GET | `/movimientos/{id}` | Buscar movimiento | ambos |
| GET | `/auditorias?usuario=&operacion=&entidad=` | **Auditorías por usuario o tipo de operación** | ADMIN |
| GET | `/reportes/resumen?top=5` | **Stock total por bodega y productos más movidos** | ambos |

### Ejemplos

**Login**
```http
POST /auth/login
Content-Type: application/json

{ "username": "admin", "password": "admin123" }
```
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsInJvbCI6IkFETUlOIi...",
  "tipo": "Bearer",
  "username": "admin",
  "rol": "ADMIN",
  "expiraEnMinutos": 60
}
```
Todas las demás peticiones llevan el header `Authorization: Bearer <token>`.

**Crear bodega** (ADMIN)
```http
POST /bodegas
{ "nombre": "Bodega Sur Cali", "ubicacion": "Cali - Acopi", "capacidad": 800, "encargado": "Sofia Diaz" }
```

**Crear producto** (ADMIN). El stock empieza en 0.
```http
POST /productos
{ "nombre": "Teclado mecanico", "categoria": "Tecnologia", "precio": 250000 }
```

**Registrar movimientos**. La fecha y el usuario responsable se toman solos (del token).
```http
POST /movimientos
{ "tipo": "ENTRADA", "bodegaDestinoId": 1,
  "detalles": [ { "productoId": 9, "cantidad": 20 } ] }

POST /movimientos
{ "tipo": "TRANSFERENCIA", "bodegaOrigenId": 1, "bodegaDestinoId": 3,
  "detalles": [ { "productoId": 1, "cantidad": 5 }, { "productoId": 5, "cantidad": 30 } ] }

POST /movimientos
{ "tipo": "SALIDA", "bodegaOrigenId": 1,
  "detalles": [ { "productoId": 2, "cantidad": 3 } ] }
```

**Consultas**
```http
GET /productos/stock-bajo
GET /movimientos/rango?inicio=2026-11-01&fin=2026-11-30
GET /auditorias?usuario=empleado&operacion=UPDATE
GET /reportes/resumen
```

**Respuesta del reporte**
```json
{
  "generadoEn": "2026-12-06T23:24:48",
  "totalBodegas": 3,
  "totalProductos": 8,
  "totalMovimientos": 7,
  "productosConStockBajo": 4,
  "stockPorBodega": [
    { "bodegaId": 1, "bodega": "Bodega Central Bogota", "capacidad": 5000, "stockTotal": 195 },
    { "bodegaId": 2, "bodega": "Bodega Norte Medellin", "capacidad": 3000, "stockTotal": 101 },
    { "bodegaId": 3, "bodega": "Bodega Costa Barranquilla", "capacidad": 2000, "stockTotal": 116 }
  ],
  "productosMasMovidos": [
    { "productoId": 8, "producto": "Caja carton mediana", "unidadesMovidas": 370, "cantidadMovimientos": 3 },
    { "productoId": 5, "producto": "Resma papel carta", "unidadesMovidas": 250, "cantidadMovimientos": 2 }
  ]
}
```

### Reglas del negocio
- **ENTRADA** lleva solo bodega destino y suma stock. **SALIDA** lleva solo bodega origen y resta stock. **TRANSFERENCIA** lleva las dos y mueve el stock sin cambiar el total.
- No se puede sacar más de lo que hay en la bodega (`400 Stock insuficiente`).
- Una bodega no puede pasar de su capacidad.
- El stock del producto **no se edita a mano**: solo cambia con movimientos, así cada cambio queda con fecha, usuario y bodega.
- No se puede eliminar una bodega o un producto que ya tiene movimientos (se perdería el historial).
- Los movimientos no se editan ni se borran: son el historial del inventario.

### Errores (JSON personalizado)

| Código | Cuándo | Ejemplo de `errorCode` |
|---|---|---|
| 400 | Validaciones (`@NotNull`, `@Size`, `@Min`...), JSON mal formado, reglas de negocio | `VALIDATION_FAILED`, `BUSINESS_RULE_VIOLATION` |
| 401 | Sin token, token inválido o vencido, credenciales incorrectas | `UNAUTHORIZED`, `INVALID_CREDENTIALS` |
| 403 | El rol no tiene permiso | `FORBIDDEN` |
| 404 | Recurso o ruta que no existe | `RESOURCE_NOT_FOUND`, `ROUTE_NOT_FOUND` |
| 500 | Error inesperado | `INTERNAL_SERVER_ERROR` |

```json
{
  "timestamp": "2026-12-06T10:15:30",
  "status": 400,
  "message": "Stock insuficiente de 'Resma papel carta' en la bodega 'Bodega Costa Barranquilla': disponible 20, solicitado 999",
  "errorCode": "BUSINESS_RULE_VIOLATION"
}
```

---

## Capturas

Las capturas de Swagger y de las pruebas están en [`docs/capturas/`](docs/capturas/).

| | |
|---|---|
| Swagger con todos los endpoints | ![Swagger](docs/capturas/01-swagger.png) |
| Login y token en Swagger | ![Login](docs/capturas/02-login-token.png) |
| Endpoint protegido con token | ![Authorize](docs/capturas/03-authorize.png) |
| Error 401 sin token | ![401](docs/capturas/04-error-401.png) |
| Frontend: resumen | ![Resumen](docs/capturas/05-frontend-resumen.png) |
| Frontend: auditoría | ![Auditoria](docs/capturas/06-frontend-auditoria.png) |

## Documentación técnica

El diagrama de clases, la arquitectura y el ejemplo de token JWT están en **[docs/DOCUMENTACION.md](docs/DOCUMENTACION.md)**.
