# LogiTrack · Sistema de gestión y auditoría de bodegas

API REST en Spring Boot para **LogiTrack S.A.**: controla el inventario de varias bodegas, registra entradas, salidas y transferencias, y audita cada cambio con el estado anterior y el nuevo en JSON. El acceso se protege con **JWT**.

| Recurso | Enlace |
|---|---|
| 📄 Documentación técnica (PDF) | [docs/LogiTrack-Documentacion-Tecnica.pdf](docs/LogiTrack-Documentacion-Tecnica.pdf) |
| 📘 Manual de usuario | [Abrir el manual en la web](https://yenico623.github.io/sistema-gestion-LogiTrack/manual-usuario/) |
| 🚀 API desplegada (Swagger) | [https://logitrack-production-9305be4f.up.railway.app/swagger-ui/index.html](https://logitrack-production-9305be4f.up.railway.app/swagger-ui/index.html) |

## Contenido

[Funcionalidades](#funcionalidades) · [Tecnologías y estructura](#tecnologías-y-estructura) · [Instalación local](#instalación-local) · [Despliegue en Railway](#despliegue-en-railway) · [Autenticación JWT](#autenticación-jwt) · [Roles y estados](#roles-y-estados) · [Endpoints](#endpoints) · [Errores](#manejo-de-errores) · [Auditoría](#auditoría) · [Pruebas](#pruebas) · [Frontend](#frontend)

## Funcionalidades

- CRUD de **bodegas, productos, ciudades y categorías**, con el stock de cada producto por bodega.
- **Movimientos** de entrada, salida y transferencia con varios productos. Valida stock, capacidad y productos repetidos; si algo falla no se guarda nada (`@Transactional`).
- **Registro de empleados** con aprobación del administrador.
- **Auditoría automática** de cada INSERT, UPDATE y DELETE.
- **Reportes**: stock bajo, movimientos por fechas, resumen por bodega y top 5 de productos más movidos.
- **Documentación** con Swagger / OpenAPI 3.

## Tecnologías y estructura

Java 17 · Spring Boot 4.0.10 · Spring Data JPA · Spring Security + JJWT 0.12.6 · MySQL 8 · Jakarta Validation · Lombok · Jackson · springdoc-openapi 3.0.0 · Maven

```
logitrack/
├── database/        Scripts SQL
└── src/main/java/com/logitrack/
    ├── model/       9 entidades JPA y sus enums
    ├── repository/  Consultas con JpaRepository y JPQL
    ├── dto/         request y response (records)
    ├── service/     Reglas de negocio
    ├── controller/  Endpoints REST
    ├── security/    JWT y Spring Security
    ├── exception/   GlobalExceptionHandler
    ├── audit/       AuditoriaListener
    └── config/      Swagger y administrador inicial
```

## Instalación local

1. Clona el repositorio y abre la carpeta `logitrack` en IntelliJ.
2. En MySQL Workbench ejecuta `logitrack/database/script_spring_boot.sql`: crea la base `logitrack_db`, sus 9 tablas y los datos iniciales.
3. Configura las variables de entorno en *Run → Edit Configurations → Environment variables*. Los datos de conexión no están en el código:
   ```
   DB_HOST=localhost;DB_PORT=3306;DB_NAME=logitrack_db;DB_USER=root;DB_PASSWORD=tu_contraseña
   ```
4. Ejecuta `LogitrackApplication` y abre Swagger en http://localhost:8080/swagger-ui/index.html

Al arrancar se crea el administrador `admin` / `Admin2026*` si no existe.

## Despliegue en Railway

La API corre en Railway con el Tomcat embebido de Spring Boot: `https://logitrack-production-9305be4f.up.railway.app`

1. Proyecto en Railway con un servicio **MySQL** y un servicio conectado a este repositorio, con **Root Directory** `/logitrack`.
2. Variables del servicio: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` y `DB_PASSWORD`, con los valores del MySQL de Railway.
3. `server.forward-headers-strategy=framework` hace que Spring reconozca el HTTPS de Railway, para que Swagger funcione en producción.
4. La configuración de CORS en `LogitrackApplication` permite que el frontend consuma la API desde otro origen.

## Autenticación JWT

1. `POST /auth/login` con `{"username": "admin", "password": "Admin2026*"}` devuelve el token:
   ```json
   { "token": "eyJhbGciOiJIUzM4NCJ9...", "tipo": "Bearer", "username": "admin", "rol": "ADMIN" }
   ```
2. En Swagger: **Authorize** y pega el token sin escribir `Bearer`. En Postman: *Authorization → Bearer Token*.
3. Cada petición envía `Authorization: Bearer <token>`. El token dura 24 horas; sin él, las rutas protegidas responden **401**.

Solo `/auth/**` y Swagger son públicos. Las contraseñas se guardan con BCrypt.

## Roles y estados

| Rol | Puede |
|---|---|
| **ADMIN** | Gestionar bodegas, productos y usuarios; ver todas las bodegas, reportes y auditorías |
| **EMPLEADO** | Consultar y registrar movimientos solo de su bodega (otra bodega → 403) |

| Estado | Significado |
|---|---|
| `PENDIENTE` | Se registró; espera aprobación y no puede ingresar |
| `ACEPTADO` | Aprobado; ya puede ingresar |
| `DECLINADO` | Solicitud rechazada: se elimina |
| `DESPEDIDO` | Inactivado: no ingresa, pero su historial se conserva |

## Endpoints

37 endpoints en 9 grupos; el detalle completo está en Swagger.

| Grupo | Rutas principales | Quién |
|---|---|---|
| Auth | `POST /auth/login`, `POST /auth/register`, `GET /auth/bodegas` | Público |
| Bodegas | `GET/POST /bodegas`, `GET/PUT/DELETE /bodegas/{id}`, `GET /bodegas/{id}/inventario` | Lectura: todos · Cambios: ADMIN |
| Productos | `GET/POST /productos`, `GET/PUT/DELETE /productos/{id}` | Lectura: todos · Cambios: ADMIN |
| Ciudades y categorías | CRUD en `/ciudades` y `/categorias` | Lectura: todos · Cambios: ADMIN |
| Movimientos | `GET/POST /movimientos`, `GET /movimientos/{id}` | Todos (empleado: su bodega) |
| Usuarios | `GET /usuarios`, `GET /usuarios/me`, `PUT /{id}/aceptar`, `DELETE /{id}/declinar`, `PUT /{id}/despedir` | ADMIN (`/me`: todos) |
| Reportes | `GET /reportes/stock-bajo?umbral=10`, `GET /reportes/movimientos?inicio=&fin=`, `GET /reportes/resumen` | Todos · Resumen: ADMIN |
| Auditorías | `GET /auditorias?usuario=&tipo=` | ADMIN |

Ejemplo, `POST /movimientos`:
```json
{
  "tipo": "TRANSFERENCIA",
  "bodegaOrigenId": 1,
  "bodegaDestinoId": 4,
  "observacion": "Reabastecimiento Bucaramanga",
  "detalles": [ { "productoId": 1, "cantidad": 5 } ]
}
```

## Manejo de errores

`GlobalExceptionHandler` (`@RestControllerAdvice`) devuelve todos los errores en el mismo JSON: `timestamp`, `status`, `error`, `mensaje`, `path` y, en validaciones, `errores` por campo.

| Código | Cuándo |
|---|---|
| 400 | Datos inválidos, duplicados o regla de negocio (stock, capacidad) |
| 401 | Sin token, token vencido o credenciales incorrectas |
| 403 | Acción sin permiso, usuario pendiente o despedido |
| 404 | El recurso no existe |
| 500 | Error inesperado (queda en el log) |

## Auditoría

- Ocho entidades llevan `@EntityListeners(AuditoriaListener.class)`.
- `@PostLoad` guarda el estado anterior; `@PostPersist`, `@PostUpdate` y `@PostRemove` registran el cambio con usuario y fecha.
- El antes y el después se guardan como JSON con Jackson; la contraseña nunca se guarda. Se consulta en `GET /auditorias`.

## Pruebas

Todas las pruebas se hicieron desde Swagger y Postman, y las auditorías se verificaron en MySQL.

| Prueba | Resultado esperado | Estado |
|---|---|---|
| Endpoint protegido sin token | 401 | ✅ |
| Login del administrador | Token JWT | ✅ |
| Crear producto con datos inválidos | 400 con el error de cada campo | ✅ |
| Buscar un recurso que no existe | 404 | ✅ |
| Reporte de stock bajo | Productos por debajo del umbral | ✅ |
| Resumen por bodega y top 5 | Totales por bodega y productos más movidos | ✅ |
| Movimiento con stock insuficiente | 400, no se guarda nada | ✅ |
| Empleado consulta otra bodega | 403 | ✅ |
| Auditoría en la base de datos | JSON de antes y después | ✅ |

### Sin token: 401
![Acceso sin token](docs/capturas/01-sin-token-401.png)

### Login: token JWT
![Login con token](docs/capturas/02-login-token.png)

### Validaciones: 400
![Validación 400](docs/capturas/03-validacion-400.png)
![Detalle validación 400](docs/capturas/04-validacion-400-detalle.png)

### Recurso no encontrado: 404
![404](docs/capturas/05-no-encontrado-404.png)
![Detalle 404](docs/capturas/06-no-encontrado-404-detalle.png)

### Reporte de stock bajo
![Stock bajo](docs/capturas/07-stock-bajo.png)
![Detalle stock bajo](docs/capturas/08-stock-bajo-detalle.png)

### Resumen por bodega
![Resumen](docs/capturas/09-resumen.png)
![Resumen parte 2](docs/capturas/10-resumen-2.png)
![Resumen parte 3](docs/capturas/11-resumen-3.png)

### Auditoría en MySQL
![Tabla auditoria](docs/capturas/12-auditoria-mysql.png)

## Frontend

El frontend (HTML, CSS y JavaScript con Chart.js) consume esta API y muestra a cada rol solo lo que le corresponde. **Por indicación del docente no está en este repositorio**: se presenta en vivo desde el computador de la autora.

Vistas principales:

| Ingreso | Dashboard del administrador |
|---|---|
| ![Login](docs/capturas/front-login.png) | ![Dashboard admin](docs/capturas/front-dashboard-admin.png) |

| Aprobación de usuarios | Historial de movimientos |
|---|---|
| ![Usuarios](docs/capturas/front-usuarios.png) | ![Movimientos](docs/capturas/front-movimientos.png) |

| Auditorías | Dashboard del empleado |
|---|---|
| ![Auditorías](docs/capturas/front-auditorias.png) | ![Dashboard empleado](docs/capturas/front-dashboard-empleado.png) |

## Autora

**Yenifer Cortez**: Técnico Laboral en Programación de Software, Campuslands.
