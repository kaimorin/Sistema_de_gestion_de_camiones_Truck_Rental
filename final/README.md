# TRUCK RENTAL — Backend MySQL + MongoDB

Proyecto backend del caso **TRUCK RENTAL**: API REST en **Spring Boot 3.5 / Java 21** con
**persistencia poliglota**:

- **MySQL 8**: datos relacionales (clientes, camiones, empleados, catálogos, arriendos).
- **MongoDB 7**: documentos espejo de los arriendos + logs de auditoría.

Los scripts originales del caso venían en **Oracle**; fueron portados a MySQL 8 y se
conservan en `db/original/` como referencia.

---

## 1. Estructura

```
final/
├── backend/                     API Spring Boot
│   ├── src/main/java/cl/truckrental/api/
│   │   ├── controller/          Endpoints REST
│   │   ├── service/             Lógica de negocio y doble escritura
│   │   ├── repository/          Spring Data JPA (MySQL)
│   │   ├── repository/mongo/    Spring Data MongoDB
│   │   ├── model/               Entidades JPA
│   │   ├── document/            Documentos MongoDB
│   │   ├── dto/                 DTOs de entrada/salida
│   │   ├── config/              CORS y OpenAPI
│   │   └── exception/           Manejo global de errores
│   ├── src/main/resources/application.yml
│   ├── Dockerfile
│   └── pom.xml
├── db/
│   ├── mysql/
│   │   ├── 01_schema.sql        Tablas, FKs, LOG_ARRIENDO
│   │   ├── 02_data.sql          Poblado (163 arriendos, 111 clientes...)
│   │   └── 03_procedures.sql    Funciones, procedimientos y triggers
│   ├── mongo/
│   │   └── 01_seed.js           Seed de arriendos y log_arriendo
│   ├── oracle/
│   │   └── 01_plsql_pauta.sql   Evidencia PL/SQL Oracle para la pauta BDY1103
│   └── original/                Scripts Oracle/Mongo originales del ZIP (y copias UTF-8)
├── docker-compose.yml           MySQL + MongoDB + backend
├── .env.example
└── README.md
```

---

## 2. Levantarlo con Docker (recomendado)

```bash
cp .env.example .env
# Windows PowerShell: Copy-Item .env.example .env
# edita .env y cambia TODAS las contraseñas
docker compose up --build
```

Servicios:

| Servicio | URL / puerto |
|---|---|
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| MySQL | localhost:3306 (base `truck_rental`) |
| MongoDB | localhost:27017 (base `truck_rental`) |

Los scripts de `db/mysql/` se ejecutan automáticamente la primera vez que se crea el
volumen de MySQL. El seed de `db/mongo/` se ejecuta la primera vez que se crea el volumen
de MongoDB.

Si cambias los scripts y quieres volver a sembrar desde cero:

```bash
docker compose down -v
docker compose up --build
```

> `down -v` borra los volúmenes. Úsalo solo en desarrollo.

### Prueba rápida de la API

Con los servicios arriba, desde la raíz del proyecto:

```powershell
.\probar-api.ps1
# otro puerto: .\probar-api.ps1 -BaseUrl http://localhost:8081
```

El script espera la API y recorre **todos los endpoints**: catálogos, listados y GET por
id (incluido 404), CRUD completo de cliente, empleado y camión, arriendos con doble
escritura MySQL/MongoDB, reportes y procedimientos, logs, sincronización y UTF-8.

También prueba las **validaciones de los DTOs** (campos obligatorios, rangos, sexo,
fechas, FK inexistentes), los **códigos de error** (400 de validación/catálogo, 404,
409 por duplicado o por borrar un registro en uso), la **integridad referencial**,
Swagger y `/actuator/health`.

Crea y elimina sus propios registros de prueba; no borra datos del seed. Al final
elimina los **logs de auditoría huérfanos** (los de arriendos ya borrados) en MySQL y
MongoDB, así la base queda igual al seed. Las rutas y recursos inexistentes responden
**404** (no 500).

---

## 3. Levantarlo local (sin Docker)

Requisitos: JDK 21, MySQL 8, MongoDB 7.

1. Ejecuta los scripts en MySQL, en orden:

```bash
mysql -u root -p --default-character-set=utf8mb4 < db/mysql/01_schema.sql
mysql -u root -p --default-character-set=utf8mb4 < db/mysql/02_data.sql
mysql -u root -p --default-character-set=utf8mb4 < db/mysql/03_procedures.sql
```

Si tu MySQL tiene binlog activo y falla al crear funciones:

```sql
SET GLOBAL log_bin_trust_function_creators = 1;
```

2. Carga el seed de Mongo:

```bash
mongosh mongodb://localhost:27017/truck_rental db/mongo/01_seed.js
```

3. Configura variables de entorno y arranca:

```bash
cd backend
export DB_URL="jdbc:mysql://localhost:3306/truck_rental?useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true"
export DB_USERNAME=truck_user
export DB_PASSWORD=tu_password
export MONGO_URI="mongodb://localhost:27017/truck_rental"
./mvnw spring-boot:run
```

En Windows (PowerShell):

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/truck_rental?useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true"
$env:DB_USERNAME="truck_user"
$env:DB_PASSWORD="tu_password"
$env:MONGO_URI="mongodb://localhost:27017/truck_rental"
.\mvnw.cmd spring-boot:run
```

4. Tests (no necesitan MySQL ni MongoDB reales):

```bash
cd backend
./mvnw test
```

Los tests usan H2 en modo MySQL y un mapeo de documentos MongoDB en memoria.

---

## 4. Variables de entorno

| Variable | Default | Descripción |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/truck_rental?...` | Conexión JDBC |
| `DB_USERNAME` | `truck_user` | Usuario MySQL |
| `DB_PASSWORD` | `truck_pass` | Clave MySQL (cámbiala) |
| `MONGO_URI` | `mongodb://localhost:27017/truck_rental` | Conexión MongoDB |
| `SERVER_PORT` | `8080` | Puerto de la API |
| `CORS_ORIGIN` | `http://localhost:5173` | Origen permitido (separa varios con coma) |

---

## 5. Endpoints principales

### Clientes / camiones / empleados

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/clientes` | Lista clientes |
| GET | `/api/clientes/{run}` | Obtiene cliente |
| POST | `/api/clientes` | Crea cliente |
| PUT | `/api/clientes/{run}` | Actualiza cliente |
| DELETE | `/api/clientes/{run}` | Elimina cliente |
| GET/POST/PUT/DELETE | `/api/camiones[/{patente}]` | CRUD camiones |
| GET/POST/PUT/DELETE | `/api/empleados[/{run}]` | CRUD empleados |

### Arriendos (MySQL + MongoDB)

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/arriendos` | Arriendos desde MySQL |
| GET | `/api/arriendos/{id}` | Arriendo desde MySQL |
| POST | `/api/arriendos` | Crea en MySQL **y** en MongoDB + log |
| PUT | `/api/arriendos/{id}` | Actualiza en ambas bases |
| DELETE | `/api/arriendos/{id}` | Elimina en ambas bases |
| GET | `/api/arriendos/mongo` | Documentos desde MongoDB |
| GET | `/api/arriendos/mongo/{id}` | Documento por `id_arriendo` |
| GET | `/api/arriendos/mongo/patente/{patente}` | Documentos por patente |
| GET | `/api/arriendos/mongo/cliente/{run}` | Documentos por cliente |
| POST | `/api/arriendos/mongo/sincronizar` | Reconstruye Mongo desde MySQL |

### Catálogos y reportes

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/catalogos/{comunas,marcas,tipos-camion,tipos-salud,estados-civil,categorias-cliente,categorias-empleado,comisiones,multas}` | Catálogos |
| GET | `/api/reportes/calculo?patente=AA1001&dias=5` | Valor de arriendo + comisión |
| GET | `/api/reportes/multa?dias=7` | Multa por atraso |
| GET | `/api/reportes/historial?anio=2024` | Lee `HIST_ARRIENDO_ANUAL_CAMION` |
| POST | `/api/reportes/historial/procesar?anio=2024` | Ejecuta `sp_historial_camiones` |
| GET | `/api/reportes/clientes-bajo-promedio?anio=2026` | Lee tabla de proceso |
| POST | `/api/reportes/clientes-bajo-promedio/procesar` | Ejecuta `sp_clientes_bajo_promedio` |
| POST | `/api/reportes/procesar-todo` | Ejecuta `sp_procesar_todo` |
| GET | `/api/reportes/detalle/{patente}` | Detalle + comisión por arriendo |

### Logs

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/logs/mysql` | Últimos 100 logs de MySQL |
| GET | `/api/logs/mysql/arriendo/{id}` | Logs MySQL de un arriendo |
| GET | `/api/logs/mongo` | Logs desde MongoDB |
| GET | `/api/logs/mongo/arriendo/{id}` | Logs Mongo de un arriendo |

---

## 6. Cómo se conectan las dos bases

Al crear/actualizar/eliminar un arriendo:

1. **MySQL** guarda el registro en `arriendo_camion`.
   El trigger `trg_arriendo_ai/au/ad` escribe en `log_arriendo` con nivel `FILA`.
2. **MongoDB** guarda/actualiza el documento espejo en `arriendos` con datos
   desnormalizados del cliente y del camión.
3. **MongoDB** registra en `log_arriendo` un evento con nivel `SENTENCIA`
   (`INSERT`, `UPDATE`, `DELETE`).

La operación es transaccional para MySQL. Si MongoDB falla, la excepción revierte la
transacción de MySQL (no queda un arriendo solo en una base).

Si necesitas reconstruir Mongo (por ejemplo, sembraste solo MySQL), usa:

```bash
curl -X POST http://localhost:8080/api/arriendos/mongo/sincronizar
```

---

## 7. Diferencias Oracle → MySQL

| Oracle | MySQL 8 |
|---|---|
| `NUMBER(n)` | `INT` / `BIGINT` / `DECIMAL` según el caso |
| `VARCHAR2(n)` | `VARCHAR(n)` |
| `SEQ_*.NEXTVAL` | `AUTO_INCREMENT` + IDs explícitos en el seed |
| `GENERATED ALWAYS AS IDENTITY` | `AUTO_INCREMENT` |
| `DBMS_OUTPUT.PUT_LINE` | Se eliminó; los procedimientos devuelven result sets o el backend responde JSON |
| `PKG_TRUCK_RENTAL` | Funciones/procedimientos sueltos (`fn_comision`, `sp_detalle_arriendos`, ...) |
| Trigger de nivel `SENTENCIA` | **No existe en MySQL**. El backend escribe el log `SENTENCIA` |
| Trigger `FOR EACH ROW` | Se mantiene: `trg_arriendo_bi/bu/ai/au/ad` |
| `SYSDATE` | `CURDATE()` / `NOW()` |
| Fechas `DD/MM/YYYY` implícitas | Fechas ISO `YYYY-MM-DD` |

Los scripts originales están en `db/original/`.

> En MySQL sobre Linux los nombres de tabla **distinguen mayúsculas**. Usa siempre
> minúsculas, igual que en `01_schema.sql` (`cliente`, `camion`, `tipo_salud`, ...).

### 7.1 Evidencia PL/SQL para la pauta BDY1103 (Oracle)

La pauta de BDY1103 evalúa PL/SQL de Oracle. La aplicación de este proyecto corre en
MySQL 8 (según lo acordado), así que los objetos que MySQL no puede representar se
conservan/completan en `db/oracle/01_plsql_pauta.sql`, que **no ejecuta el backend** y
sirve como evidencia para la defensa:

- Funciones y procedimientos con y sin parámetros (del ZIP).
- `PKG_TRUCK_RENTAL` con función privada `fn_porc_comision` y API pública.
- `RECORD` + `VARRAY` de registros (`SP_RESUMEN_CAMIONES`).
- Cursor explícito con parámetro y loops anidados (`SP_DETALLE_POR_ANIO`).
- Excepciones predefinidas y definidas por el usuario.
- Triggers de nivel `SENTENCIA` y `FILA`, con la validación `dias_solicitados > 0`.
- Crea `LOG_ARRIENDO`, que el DDL original del ZIP no traía.

Orden de ejecución en Oracle (SQL*Plus / SQL Developer):

```sql
@db/original/utf8/2.1.5 Creación y poblado de tablas de TRUCK RENTAL.sql
@db/original/utf8/insercion_de_datos.sql
@db/oracle/01_plsql_pauta.sql
```

> No se pudo ejecutar este script aquí porque el equipo no tiene Oracle instalado. En
> MySQL los equivalentes ya están en `db/mysql/03_procedures.sql` (funciones,
> procedimientos y triggers de fila; el log `SENTENCIA` lo registra el backend).

---

## 8. Datos sembrados

MySQL:

- 47 comunas
- 9 marcas
- 25 camiones
- 111 clientes
- 24 empleados
- 163 arriendos
- 5 comisiones y 5 tramos de multas

MongoDB:

- 3 documentos espejo de los primeros arriendos (ids 1, 2 y 3) para probar las
  consultas de inmediato.
- El resto de los arriendos se reconstruye con
  `POST /api/arriendos/mongo/sincronizar`.
- `log_arriendo` arranca vacío: se llena con la actividad del backend
  (`SENTENCIA`) y de los triggers de MySQL (`FILA`).

Las fechas relativas del script Oracle (`SYSDATE - N`) se resolvieron tomando **2026**
como año base.

> El ZIP original traía los acentos corruptos (caracteres U+FFFD). Se repararon por
> contexto los nombres de comunas, apellidos y `N°` de direcciones. Si aparece algún
> texto raro, corrígelo en `db/mysql/02_data.sql`.

---

## 9. Seguridad

- **No subas `.env` a Git** (ya está en `.gitignore`).
- Cambia `DB_PASSWORD`, `MYSQL_ROOT_PASSWORD` y cualquier credencial de ejemplo antes de
  desplegar.
- Este backend **no incluye autenticación/JWT todavía**. No lo expongas a Internet tal
  como está. El siguiente paso natural es agregar Spring Security + JWT, igual que en
  `Backend/nutrivida-backend-fixed`.
- CORS está limitado a `CORS_ORIGIN`; no uses `*` en producción.

---

## 10. Siguientes pasos sugeridos

1. Agregar Spring Security + JWT (login, refresh, roles).
2. Migraciones versionadas con Flyway o Liquibase en vez de scripts manuales.
3. Tests de integración con Testcontainers (MySQL + MongoDB reales).
4. Validar que el RUN chileno tenga dígito verificador correcto.
5. Exponer métricas y health sin que Mongo bloquee `/actuator/health`
   (o usar un perfil de desarrollo sin el indicador de Mongo).
