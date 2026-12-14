# Microservicios Banco — Clientes y Cuentas

Solución de la prueba técnica Backend con **arquitectura de microservicios**: dos servicios Spring Boot
que se comunican de forma **asíncrona** mediante RabbitMQ, cada uno con su propia base de datos
PostgreSQL, desplegados con Docker Compose.

📦 **Repositorio:** [github.com/JulianFAS20/banco-microservicios](https://github.com/JulianFAS20/banco-microservicios)

| Microservicio | Responsabilidad | Puerto | Base de datos |
|---|---|---|---|
| `clientes-service` | Persona y Cliente (CRUD) | 8081 | `clientes_db` |
| `cuentas-service` | Cuenta, Movimiento y Reportes | 8082 | `cuentas_db` |

## 🚀 Inicio rápido: un solo clic

El único requisito es tener **Docker Desktop** instalado. No hace falta Java, Maven ni ejecutar comandos:
los scripts de la carpeta [`scripts/`](scripts) verifican el entorno, compilan, levantan todo el sistema y
esperan a que esté listo.

```bash
git clone https://github.com/JulianFAS20/banco-microservicios.git
cd banco-microservicios
```

| Sistema operativo | ▶️ Levantar el sistema | ⏹️ Detener y limpiar |
|---|---|---|
| **Windows** | Doble clic en **`scripts\start-local.bat`** | Doble clic en **`scripts\stop-local.bat`** |
| **macOS** | Doble clic en **`scripts/start-local.command`** | Doble clic en **`scripts/stop-local.command`** |
| **Linux** (o terminal de macOS) | `./scripts/start-local.sh` | `./scripts/stop-local.sh` |

El script de inicio:

1. Verifica que Docker esté instalado y en ejecución (en Windows y macOS abre Docker Desktop si está cerrado).
2. Construye las imágenes y levanta los cuatro contenedores: `postgres`, `rabbitmq`, `clientes-service` y `cuentas-service`.
3. Espera a que todos los servicios reporten estado **saludable** (health checks).
4. Muestra las URLs listas para usar:

```
=================================================================
   Sistema en ejecucion
=================================================================
   API Clientes ........ http://localhost:8081/api/clientes
   API Cuentas ......... http://localhost:8082/api/cuentas
   API Movimientos ..... http://localhost:8082/api/movimientos
   API Reportes ........ http://localhost:8082/api/reportes?fecha=AAAA-MM-DD,AAAA-MM-DD&cliente={clienteId}
   Consola RabbitMQ .... http://localhost:15672  (guest / guest)
   PostgreSQL .......... localhost:5432  (postgres / postgres)
```

La primera ejecución tarda unos minutos (descarga de imágenes y dependencias); las siguientes son mucho más rápidas.
Luego se puede validar todo con la [colección de Postman](#validación-con-postman).

El script de detención (`stop-local`) detiene los contenedores y elimina la red, el volumen de datos y las
imágenes construidas de los microservicios, dejando el entorno limpio. Conserva las imágenes base
(`postgres`, `rabbitmq`) para que el siguiente inicio sea más rápido.

| Archivo en `scripts/` | Función |
|---|---|
| `start-local.bat` / `stop-local.bat` | Lanzadores de doble clic para Windows; ejecutan el `.ps1` correspondiente |
| `start-local.ps1` / `stop-local.ps1` | Lógica en PowerShell (Windows) |
| `start-local.command` / `stop-local.command` | Lanzadores de doble clic para macOS; ejecutan el `.sh` correspondiente |
| `start-local.sh` / `stop-local.sh` | Lógica en Bash (macOS / Linux) |

> **macOS / Linux:** si el sistema no permite ejecutar los scripts (por ejemplo, al descomprimir el `.zip`),
> otorgar permisos una sola vez con `chmod +x scripts/*.sh scripts/*.command`. En macOS, si Gatekeeper
> bloquea el primer doble clic, usar clic derecho → **Abrir**.

### Detener sin borrar nada (alternativa manual)

```bash
docker compose stop       # pausa los contenedores conservando datos e imágenes
docker compose down       # elimina los contenedores conservando los datos
```

### Despliegue manual (alternativa)

Equivale a lo que hacen los scripts:

```bash
docker compose up -d --build
```

La base de datos se crea automáticamente con [`BaseDatos.sql`](BaseDatos.sql) y los microservicios esperan
a que PostgreSQL y RabbitMQ estén saludables antes de iniciar. Health checks:
http://localhost:8081/actuator/health y http://localhost:8082/actuator/health.

> Si los puertos 5432, 5672, 15672, 8081 u 8082 están ocupados, liberarlos o ajustar el mapeo de
> puertos en `docker-compose.yml`.

## Tecnologías

- Java 21, Spring Boot 4.1.3 (Web MVC, Data JPA, Validation, AMQP, Actuator), Maven (wrapper incluido)
- PostgreSQL 16, RabbitMQ 4.1
- JUnit 5, Mockito, AssertJ, Testcontainers, Karate DSL
- Docker / Docker Compose

## Validación con Postman

Importar [`postman/Microservicios-Banco.postman_collection.json`](postman/Microservicios-Banco.postman_collection.json)
y ejecutarla completa con el **Collection Runner**, en orden, sobre una base limpia
(`docker compose down -v && docker compose up -d`). La colección reproduce los casos de uso 1 a 5 del
enunciado e incluye pruebas automáticas de cada respuesta (códigos HTTP, saldos, "Saldo no disponible", etc.).

Variables: `clientesUrl = http://localhost:8081/api`, `cuentasUrl = http://localhost:8082/api`.

## Pruebas automatizadas

```bash
./mvnw clean verify          # Linux / macOS
mvnw.cmd clean verify        # Windows
```

Requiere Docker encendido (Testcontainers levanta PostgreSQL y RabbitMQ reales).

| Tipo | Clase | Qué valida |
|---|---|---|
| Unitaria (F5) | `ClienteTest` | Entidad de dominio Cliente: creación, herencia de Persona, estado, invariantes |
| Unitaria | `CuentaTest` | Reglas de saldo: depósitos, retiros, "Saldo no disponible", corrección de movimientos |
| Unitaria (Mockito) | `ClienteServiceTest`, `MovimientoServiceTest` | Casos de uso aislados de la infraestructura |
| Integración (F6) | `ClienteIntegrationTest` | HTTP → PostgreSQL → publicación del evento en RabbitMQ |
| Integración (F6) | `CuentasIntegrationTest` | Evento asíncrono → cuenta → movimientos → reporte → baja de cliente |
| Karate | `ClientesKarateTest`, `CuentasKarateTest` | Features `src/test/resources/karate/*.feature` contra la API levantada |

Las pruebas Karate se ejecutan con un runner JUnit, por lo que corren junto con el resto de pruebas en `mvn test`.

## API

Todas las rutas usan el prefijo `/api`. Los errores se devuelven en formato
[ProblemDetail (RFC 9457)](https://www.rfc-editor.org/rfc/rfc9457):

```json
{
  "type": "about:blank",
  "title": "Unprocessable Content",
  "status": 422,
  "detail": "Saldo no disponible",
  "instance": "/api/movimientos",
  "timestamp": "2026-12-12T20:15:30.123Z"
}
```

### Clientes — `clientes-service` (8081)

| Verbo | Ruta | Descripción |
|---|---|---|
| POST | `/api/clientes` | Crear cliente (201 + `Location`) |
| GET | `/api/clientes` | Listar clientes |
| GET | `/api/clientes/{clienteId}` | Consultar un cliente |
| PUT | `/api/clientes/{clienteId}` | Reemplazar los datos del cliente |
| PATCH | `/api/clientes/{clienteId}` | Actualizar campos puntuales (p. ej. `estado`) |
| DELETE | `/api/clientes/{clienteId}` | Eliminar cliente (204) |

```json
POST /api/clientes
{
  "clienteId": "jlema",
  "nombre": "Jose Lema",
  "genero": "MASCULINO",
  "edad": 35,
  "identificacion": "1712345678",
  "direccion": "Otavalo sn y principal",
  "telefono": "098254785",
  "contrasena": "1234",
  "estado": true
}
```

La contraseña se almacena con hash **BCrypt** y nunca se incluye en las respuestas.

### Cuentas — `cuentas-service` (8082)

| Verbo | Ruta | Descripción |
|---|---|---|
| POST | `/api/cuentas` | Crear cuenta |
| GET | `/api/cuentas?clienteId=` | Listar cuentas (filtro opcional por cliente) |
| GET | `/api/cuentas/{numeroCuenta}` | Consultar cuenta |
| PUT | `/api/cuentas/{numeroCuenta}` | Actualizar tipo y estado |
| PATCH | `/api/cuentas/{numeroCuenta}` | Actualización parcial |

```json
POST /api/cuentas
{ "numeroCuenta": "478758", "tipoCuenta": "AHORROS", "saldoInicial": 2000, "estado": true, "clienteId": "jlema" }
```

### Movimientos — `cuentas-service` (8082)

| Verbo | Ruta | Descripción |
|---|---|---|
| POST | `/api/movimientos` | Registrar movimiento: valor **positivo = depósito**, **negativo = retiro** |
| GET | `/api/movimientos?numeroCuenta=` | Listar movimientos (filtro opcional por cuenta) |
| GET | `/api/movimientos/{id}` | Consultar movimiento |
| PUT | `/api/movimientos/{id}` | Corregir el valor del **último** movimiento de la cuenta |

```json
POST /api/movimientos
{ "numeroCuenta": "478758", "valor": -575 }
```

Si el saldo no alcanza, la API responde **422** con `"detail": "Saldo no disponible"` y no se registra nada.

### Reporte "Estado de cuenta" — `cuentas-service` (8082)

```
GET /api/reportes?fecha=2022-02-01,2022-02-10&cliente=mmontalvo
```

- `fecha`: rango `fechaInicio,fechaFin` en formato `yyyy-MM-dd` (ambas inclusive).
- `cliente`: `clienteId`.

Devuelve las cuentas del cliente con su saldo inicial y disponible, totales de depósitos/retiros del
periodo y el detalle de movimientos con los campos del enunciado:

```json
{
  "clienteId": "mmontalvo",
  "cliente": "Marianela Montalvo",
  "fechaInicio": "2022-02-01",
  "fechaFin": "2022-02-10",
  "cuentas": [
    {
      "numeroCuenta": "225487",
      "tipo": "CORRIENTE",
      "saldoInicial": 100.00,
      "saldoDisponible": 700.00,
      "estado": true,
      "totalDepositos": 600.00,
      "totalRetiros": 0,
      "movimientos": [
        {
          "fecha": "2022-02-10T10:15:00",
          "cliente": "Marianela Montalvo",
          "numeroCuenta": "225487",
          "tipo": "CORRIENTE",
          "saldoInicial": 100.00,
          "estado": true,
          "tipoMovimiento": "DEPOSITO",
          "movimiento": 600.00,
          "saldoDisponible": 700.00
        }
      ]
    }
  ]
}
```

## Arquitectura

### Vista general

```
                    HTTP                                   HTTP
                     |                                       |
           +---------v---------+                   +---------v---------+
           |  clientes-service |                   |  cuentas-service  |
           |  Persona/Cliente  |                   | Cuenta/Movimiento |
           +----+---------+----+                   +----+---------+----+
                |         |   evento cliente.*          ^         |
                |         +--------> RabbitMQ ----------+         |
                v                 (clientes.exchange)             v
          [clientes_db]                                     [cuentas_db]
```

- **Base de datos por servicio**: ningún servicio lee la base del otro.
- **Comunicación asíncrona**: al crear, actualizar o eliminar un cliente, `clientes-service` publica un
  evento en el exchange `clientes.exchange` (tipo *topic*, routing keys `cliente.creado|actualizado|eliminado`).
  `cuentas-service` lo consume desde la cola `cuentas.clientes.queue` y mantiene una réplica mínima del
  cliente (`cliente_snapshot`). Así puede validar la creación de cuentas y armar el reporte sin llamadas
  síncronas entre servicios (los servicios no se acoplan en disponibilidad).
- La baja de un cliente inactiva sus cuentas en `cuentas-service`.

### Arquitectura hexagonal (puertos y adaptadores) en cada servicio

```
domain/                    <- núcleo: modelo, reglas de negocio y excepciones. Sin Spring ni JPA.
  model/  exception/
  port/in/                 <- puertos de entrada (casos de uso)
  port/out/                <- puertos de salida (repositorios, publicador de eventos, cifrado)
application/service/       <- implementación de los casos de uso (orquesta, define transacciones)
infrastructure/
  adapter/in/web/          <- controladores REST, DTOs, manejo global de errores
  adapter/in/messaging/    <- consumidor RabbitMQ (cuentas-service)
  adapter/out/persistence/ <- entidades JPA y repositorios Spring Data (patrón Repository)
  adapter/out/messaging/   <- publicador RabbitMQ (clientes-service)
  config/
```

Las dependencias apuntan siempre hacia el dominio. Las reglas de negocio viven en las entidades
(`Cuenta.registrarMovimiento`, `Cliente`), por lo que se prueban sin base de datos ni Spring.

### Decisiones de diseño

| Tema | Decisión |
|---|---|
| Herencia Persona → Cliente | Dominio: `Cliente extends Persona`. JPA: `InheritanceType.JOINED` (tablas `persona` y `cliente` con PK compartida). |
| Identificadores | PK técnica autogenerada + claves de negocio únicas (`clienteId`, `identificacion`, `numeroCuenta`). |
| Dinero | `BigDecimal` con escala 2 y `NUMERIC(15,2)` en base de datos. |
| F2 Movimientos | El signo del valor define el tipo (depósito/retiro). Cada movimiento guarda el saldo resultante, lo que deja un histórico auditable de transacciones. `saldoInicial` es inmutable y `saldoDisponible` se actualiza en la misma transacción. |
| F3 Saldo no disponible | Excepción de dominio `SaldoNoDisponibleException` → `GlobalExceptionHandler` → HTTP 422 con el mensaje exacto. |
| Concurrencia | Bloqueo pesimista (`SELECT ... FOR UPDATE`) de la cuenta al registrar un movimiento, más `@Version` (bloqueo optimista) como red de seguridad. Evita que dos retiros simultáneos usen el mismo saldo. |
| Actualizar movimientos | Solo se permite corregir el **último** movimiento de la cuenta: se revierte su efecto y se aplica el nuevo valor, sin romper los saldos históricos. No se exponen borrados de movimientos (requisito CRU). |
| Eventos tras commit | El evento se publica después del commit de la transacción, para no anunciar cambios que terminen en rollback. |
| Consumidor idempotente | Reprocesar un evento deja el mismo estado; los eventos más antiguos que la última actualización conocida se ignoran (llegada desordenada). |
| Contraseñas | Hash BCrypt (con sal) detrás de un puerto `PasswordEncoderPort`. |
| Errores | Formato único ProblemDetail; 400 validación, 404 no encontrado, 409 conflicto, 422 regla de negocio. |
| Esquema | `BaseDatos.sql` es la fuente del esquema; Hibernate solo lo valida (`ddl-auto=validate`). |

## Rendimiento, escalabilidad y resiliencia

**Implementado**
- Índices en claves de negocio, `cuenta(cliente_id)` y `movimiento(cuenta_id, fecha)`.
- Reporte en tres consultas fijas (cliente, cuentas, movimientos del rango con `join fetch`), sin N+1.
- Servicios *stateless* y base por servicio: se pueden escalar horizontalmente de forma independiente.
- RabbitMQ: colas durables, reintentos con *backoff* exponencial y **Dead Letter Queue**
  (`cuentas.clientes.dlq`) para mensajes que no se pueden procesar.
- Health checks (Actuator) usados por Docker Compose para el orden de arranque; reinicio automático.
- `open-in-view` desactivado; transacciones de solo lectura en consultas.

**Evolución propuesta**
- Patrón **Transactional Outbox** para garantizar la publicación del evento aun si RabbitMQ no está
  disponible en el momento del commit.
- Paginación en los listados y caché de lectura para reportes frecuentes.
- API Gateway, autenticación (OAuth2/JWT), circuit breaker (Resilience4j) para integraciones síncronas,
  métricas con Prometheus/Grafana y trazas distribuidas.
- Migraciones versionadas con Flyway.

## Estructura del repositorio

```
├── scripts/                      # inicio y detención con un clic (Windows, macOS, Linux)
├── BaseDatos.sql                 # esquema de ambas bases
├── docker-compose.yml
├── pom.xml                       # proyecto padre Maven (multi-módulo)
├── clientes-service/             # microservicio Persona/Cliente + Dockerfile
├── cuentas-service/              # microservicio Cuenta/Movimiento/Reporte + Dockerfile
└── postman/                      # colección de validación de endpoints
```
