# LogiTrack · Sistema de gestión y auditoría de bodegas

API REST en Spring Boot para **LogiTrack S.A.**: controla el inventario de varias bodegas, registra entradas, salidas y transferencias, y audita cada cambio guardando el estado anterior y el nuevo en JSON. El acceso se protege con **JWT**.

📄 Documentación técnica completa: [docs/LogiTrack-Documentacion-Tecnica.pdf](docs/LogiTrack-Documentacion-Tecnica.pdf)

📘 Manual de usuario: [docs/Manual-de-Usuario.pdf](docs/Manual-de-Usuario.pdf) · versión web en `docs/manual-usuario/index.html`

## Contenido

- [Funcionalidades](#funcionalidades)
- [Tecnologías](#tecnologías)
- [Arquitectura](#arquitectura)
- [Base de datos](#base-de-datos)
- [Instalación y ejecución](#instalación-y-ejecución)
- [Autenticación con JWT](#autenticación-con-jwt)
- [Roles y estados de usuario](#roles-y-estados-de-usuario)
- [Endpoints](#endpoints)
- [Ejemplos de peticiones](#ejemplos-de-peticiones)
- [Manejo de errores](#manejo-de-errores)
- [Auditoría](#auditoría)
- [Pruebas](#pruebas)
- [Despliegue en Tomcat](#despliegue-en-tomcat)
- [Frontend](#frontend)
- [Autora](#autora)

## Funcionalidades

- CRUD de **ciudades, categorías, bodegas y productos**.
- **Inventario por bodega**: el stock de cada producto se guarda por bodega y el total se calcula sumando.
- **Movimientos** de entrada, salida y transferencia con varios productos. Se valida stock suficiente, capacidad de la bodega y productos repetidos. Si algo falla, no se guarda nada (`@Transactional`).
- **Registro de empleados** con aprobación del administrador: pendiente, activo, declinado y despedido.
- **Auditoría automática** de creaciones, ediciones y eliminaciones, con el JSON de antes y después.
- **Reportes**: stock bajo, movimientos por rango de fechas, resumen por bodega y top 5 de productos más movidos.
- **Seguridad con JWT** sin estado y contraseñas cifradas con BCrypt.
- **Documentación interactiva** con Swagger.

## Tecnologías

| Herramienta | Versión |
|---|---|
| Java | 17 |
| Spring Boot | 4.0.10 |
| Spring Data JPA / Hibernate | 7 |
| Spring Security + JJWT | 0.12.6 |
| MySQL | 8.0 |
| springdoc-openapi (Swagger) | 3.0.0 |
| Lombok, Jakarta Validation, Jackson | — |
| Maven | 3.9+ |

## Arquitectura

Arquitectura en capas: cada petición pasa por el filtro JWT, llega al controlador, el servicio aplica las reglas de negocio y el repositorio habla con MySQL.

```
Cliente (Swagger / Postman / Frontend)
        │  Authorization: Bearer <token>
        ▼
JwtAuthenticationFilter ──► Controller ──► Service ──► Repository ──► MySQL
                                              │
                                   AuditoriaListener (JPA) ──► tabla auditoria
```

```
com.logitrack
├── model          Entidades JPA
│   └── enums      Rol, EstadoUsuario, TipoMovimiento, TipoOperacion
├── repository     Interfaces JPA con consultas personalizadas
├── dto
│   ├── request    Datos que llegan (records con validaciones)
│   └── response   Datos que se devuelven (records)
├── service        Reglas de negocio y validación de roles
├── controller     Endpoints REST
├── exception      Excepciones propias y GlobalExceptionHandler
├── security       JwtService, filtro JWT, SecurityConfig
├── config         Swagger, usuario admin inicial, SpringContext
└── audit          AuditoriaListener
```

## Base de datos

Nueve tablas normalizadas en tercera forma normal (3FN):

| Tabla | Para qué sirve |
|---|---|
| `ciudad` | Ciudades donde hay bodegas |
| `categoria` | Categorías de productos |
| `bodega` | Bodegas con capacidad, ciudad y encargado |
| `usuario` | Administradores y empleados, con su rol, estado y bodega |
| `producto` | Catálogo con SKU único, precio y categoría |
| `inventario_bodega` | Cantidad de cada producto en cada bodega |
| `movimiento` | Encabezado de entradas, salidas y transferencias |
| `detalle_movimiento` | Productos y cantidades de cada movimiento |
| `auditoria` | Historial de cambios con JSON anterior y nuevo |

Los scripts están en `src/main/resources`: `schema.sql` crea las tablas y `data.sql` inserta los datos iniciales.

## Instalación y ejecución

### Requisitos

- JDK 17
- MySQL 8
- Maven (o el wrapper `mvnw` incluido)
- IntelliJ IDEA (recomendado)

### Pasos

1. **Clona el repositorio**
   ```bash
   git clone <url-del-repositorio>
   cd logitrack
   ```

2. **Crea la base de datos** ejecutando en MySQL Workbench, en este orden:
   ```
   src/main/resources/schema.sql
   src/main/resources/data.sql
   ```

3. **Configura la contraseña de MySQL como variable de entorno.** El archivo `application.properties` la lee así, para que no quede en el repositorio:
   ```properties
   spring.datasource.password=${DB_PASSWORD}
   ```
   En IntelliJ: *Run → Edit Configurations → Environment variables* → `DB_PASSWORD=tu_contraseña`.

4. **Ejecuta la aplicación** desde `LogitrackApplication` o con:
   ```bash
   ./mvnw spring-boot:run
   ```

5. **Abre Swagger:** http://localhost:8080/swagger-ui/index.html

Al arrancar, el sistema crea el administrador si no existe:

| Usuario | Contraseña |
|---|---|
| `admin` | `Admin2026*` |

## Autenticación con JWT

1. Haz login en `POST /auth/login`:
   ```json
   {
     "username": "admin",
     "password": "Admin2026*"
   }
   ```
2. La respuesta trae el token:
   ```json
   {
     "token": "eyJhbGciOiJIUzI1NiJ9...",
     "username": "admin",
     "rol": "ADMIN"
   }
   ```
3. En Swagger, haz clic en **Authorize** y pega el token (sin escribir `Bearer`).
4. En Postman, en la pestaña *Authorization*, elige **Bearer Token** y pega el token.

El token dura 24 horas. Sin token, cualquier endpoint protegido responde **401**.

## Roles y estados de usuario

| Rol | Qué puede hacer |
|---|---|
| **ADMIN** | Todo: gestiona bodegas, productos y usuarios, ve todas las bodegas, reportes y auditorías |
| **EMPLEADO** | Consulta y registra movimientos solo de su bodega |

Los roles se validan en los servicios (`UsuarioActualService.validarAdmin()`); si un empleado intenta una acción de administrador, recibe **403**.

| Estado | Significado |
|---|---|
| `PENDIENTE` | Se registró y espera aprobación; no puede ingresar |
| `ACEPTADO` | Aprobado por el administrador; ya puede ingresar |
| Declinado | La solicitud se elimina de la base de datos |
| `DESPEDIDO` | Inactivado: no ingresa, pero su historial se conserva |

## Endpoints

37 endpoints en 9 grupos. Todos, excepto los de `/auth`, requieren token.

| Grupo | Método y ruta | Descripción | Rol |
|---|---|---|---|
| Auth | `POST /auth/login` | Iniciar sesión y obtener token | Público |
| | `POST /auth/register` | Solicitar acceso como empleado | Público |
| | `GET /auth/bodegas` | Bodegas para el formulario de registro | Público |
| Ciudades | `GET/POST /ciudades`, `GET/PUT/DELETE /ciudades/{id}` | CRUD de ciudades | Lectura: todos · Escritura: ADMIN |
| Categorías | `GET/POST /categorias`, `GET/PUT/DELETE /categorias/{id}` | CRUD de categorías | Lectura: todos · Escritura: ADMIN |
| Bodegas | `GET/POST /bodegas`, `GET/PUT/DELETE /bodegas/{id}` | CRUD de bodegas | Lectura: todos · Escritura: ADMIN |
| | `GET /bodegas/{id}/inventario` | Stock de una bodega | Todos (empleado: solo la suya) |
| Productos | `GET/POST /productos`, `GET/PUT/DELETE /productos/{id}` | CRUD de productos | Lectura: todos · Escritura: ADMIN |
| Usuarios | `GET /usuarios/me` | Datos del usuario con sesión | Todos |
| | `GET /usuarios` | Lista de usuarios con filtro por estado | ADMIN |
| | `PUT /usuarios/{id}/aceptar?bodegaId=` | Aprobar y asignar bodega | ADMIN |
| | `DELETE /usuarios/{id}/declinar` | Rechazar solicitud | ADMIN |
| | `PUT /usuarios/{id}/despedir` | Inactivar empleado | ADMIN |
| Movimientos | `GET /movimientos`, `GET /movimientos/{id}` | Historial | Todos (empleado: su bodega) |
| | `POST /movimientos` | Registrar entrada, salida o transferencia | Todos |
| Auditorías | `GET /auditorias` | Cambios con filtros por usuario y tipo | ADMIN |
| Reportes | `GET /reportes/stock-bajo?umbral=10` | Productos bajo el umbral | Todos |
| | `GET /reportes/movimientos?inicio=&fin=` | Movimientos entre dos fechas | Todos |
| | `GET /reportes/resumen` | Stock por bodega y top 5 de productos | ADMIN |

La lista completa, con los cuerpos de ejemplo, está en Swagger.

## Ejemplos de peticiones

### Registrar una transferencia

`POST /movimientos`
```json
{
  "tipo": "TRANSFERENCIA",
  "bodegaOrigenId": 1,
  "bodegaDestinoId": 4,
  "observacion": "Reabastecimiento Bucaramanga",
  "detalles": [
    { "productoId": 1, "cantidad": 5 },
    { "productoId": 3, "cantidad": 10 }
  ]
}
```

Reglas por tipo:

| Tipo | Origen | Destino |
|---|---|---|
| `ENTRADA` | No lleva | Obligatorio |
| `SALIDA` | Obligatorio | No lleva |
| `TRANSFERENCIA` | Obligatorio | Obligatorio y distinto al origen |

### Crear un producto

`POST /productos`
```json
{
  "sku": "TEC-010",
  "nombre": "Teclado mecánico",
  "precio": 180000,
  "categoriaId": 1
}
```

### Consultar movimientos por fechas

`GET /reportes/movimientos?inicio=2026-12-01&fin=2026-12-15`

## Manejo de errores

Todos los errores vuelven en el mismo formato JSON, desde `GlobalExceptionHandler`:

```json
{
  "mensaje": "Datos inválidos",
  "errores": {
    "precio": "El precio debe ser mayor a 0"
  }
}
```

| Código | Cuándo ocurre |
|---|---|
| 400 | Datos inválidos, dato duplicado o regla de negocio incumplida (stock o capacidad insuficiente) |
| 401 | Sin token, token vencido o credenciales incorrectas |
| 403 | Un empleado intenta una acción de administrador o de otra bodega |
| 404 | El recurso no existe |
| 500 | Error inesperado (queda registrado en el log) |

## Auditoría

Ocho entidades llevan `@EntityListeners(AuditoriaListener.class)`. Sin que el servicio tenga que hacer nada:

- `@PostLoad` guarda una foto de la entidad al leerla.
- `@PostPersist`, `@PostUpdate` y `@PostRemove` registran la operación con el usuario, la fecha, la entidad y su id.
- El estado anterior y el nuevo se guardan como JSON con Jackson. La contraseña nunca se guarda.

Ejemplo de un registro de edición:

| tipo_operacion | entidad | valor_anterior | valor_nuevo |
|---|---|---|---|
| UPDATE | InventarioBodega | `{"cantidad": 40, ...}` | `{"cantidad": 35, ...}` |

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

## Despliegue en Tomcat

1. En el `pom.xml`, el empaquetado es `war` y Tomcat queda con scope `provided`:
   ```xml
   <packaging>war</packaging>
   ```
   ```xml
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-tomcat</artifactId>
       <scope>provided</scope>
   </dependency>
   ```
2. La clase principal extiende `SpringBootServletInitializer`.
3. Genera el archivo:
   ```bash
   ./mvnw clean package -DskipTests
   ```
4. Copia `target/logitrack-0.0.1-SNAPSHOT.war` a la carpeta `webapps` de Tomcat 11 y renómbralo `logitrack.war`.
5. Define la variable de entorno `DB_PASSWORD` en Tomcat (`bin/setenv.bat` o `bin/setenv.sh`).
6. Inicia Tomcat con `bin/startup.bat` (Windows) o `bin/startup.sh` (Linux/Mac).
7. La API queda en `http://localhost:8080/logitrack` y Swagger en `http://localhost:8080/logitrack/swagger-ui/index.html`.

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
