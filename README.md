# TP Final — Ecosistema de microservicios FinTech

Ecosistema de cuatro aplicaciones Spring Boot independientes: dos microservicios de negocio que se comunican mediante Feign Client, un registro de servicios con Eureka y un servidor de configuración centralizada que lee sus propiedades desde un repositorio remoto en GitHub.

**Repositorio:** https://github.com/aguinat/tp-microservicios

## Arquitectura

| Proyecto | Rol | Puerto | URL |
|---|---|---|---|
| config-server | Entrega a cada servicio su configuración, leída del repositorio remoto | 8888 | http://localhost:8888 |
| eureka-server | Registro y descubrimiento de servicios (dashboard web) | 8761 | http://localhost:8761 |
| customer-service | Gestiona clientes y consulta sus productos vía Feign | 8081 | http://localhost:8081 |
| product-service | Gestiona productos: cuentas, tarjetas, préstamos e inversiones | 8082 | http://localhost:8082 |

**Cómo se comunican.** Al arrancar, `customer-service` y `product-service` le piden su configuración al `config-server`, que la obtiene del repositorio remoto. Luego se registran en el `eureka-server` con sus nombres lógicos. Cuando `customer-service` necesita los productos de un cliente, no usa una URL fija: invoca la interfaz Feign declarada con el nombre `product-service`, y Eureka la resuelve a la instancia concreta.

## Requisitos previos

- **JDK 21**
- **Git**
- **Maven** (opcional: cada servicio incluye el Maven Wrapper)
- **Base de datos**: no requiere instalación. Cada servicio usa H2 en memoria y carga datos de ejemplo al arrancar.

Versiones: Spring Boot 4.1.1 y Spring Cloud 2025.1.4.

## Orden de arranque

Cada servicio necesita que el anterior esté disponible.

1. `config-server`
2. `eureka-server`
3. `product-service`
4. `customer-service`

## Cómo levantar cada servicio

Desde la carpeta de cada proyecto, con cualquiera de estas opciones:

```bash
mvnw spring-boot:run      # Windows (usa el Maven Wrapper incluido)
./mvnw spring-boot:run    # Linux o macOS
mvn spring-boot:run       # Con Maven instalado
```

También se puede ejecutar la clase principal de cada servicio desde el IDE.

Se debe esperar a que cada servicio muestre `Started ...Application` antes de levantar el siguiente. Tras el arranque, Feign puede tardar hasta un minuto en descubrir a `product-service`.

### Verificar que el ecosistema está operativo

| URL | Qué debe mostrar |
|---|---|
| http://localhost:8888/customer-service/default | En `propertySources`, el archivo `customer-service.yml` leído desde GitHub |
| http://localhost:8761 | `CUSTOMER-SERVICE` y `PRODUCT-SERVICE` con estado `UP` |
| http://localhost:8082/products/customer/1 | Los productos del cliente 1, consultados en forma directa |
| http://localhost:8081/customers/1/products | El mismo resultado, pero resuelto a través de Eureka y Feign |

## Endpoints principales

### customer-service (puerto 8081)

| Método | Path | Descripción | Respuestas |
|---|---|---|---|
| POST | `/customers` | Registra un cliente | 201, 400, 409 |
| GET | `/customers` | Lista todos los clientes | 200 |
| GET | `/customers/{id}` | Consulta un cliente | 200, 404 |
| PUT | `/customers/{id}` | Actualiza un cliente | 200, 400, 404, 409 |
| GET | `/customers/{id}/products` | Productos del cliente, vía Feign | 200, 404, 502, 503 |

El documento es único: registrar un cliente con un documento ya existente, o actualizar uno asignándole el documento de otro, devuelve `409 Conflict`.

En la consulta de productos, los errores de integración se distinguen según la causa: `503` cuando `product-service` está caído, inalcanzable o responde con un error propio, y `502` cuando rechaza la petición por un desajuste entre ambos servicios.

**Registrar un cliente**

```bash
curl -i -X POST http://localhost:8081/customers \
  -H "Content-Type: application/json" \
  -d '{"name":"Luis Perez","document":"20111222333","email":"luis@mail.com","balance":5000}'
```

Respuesta `201 Created`:

```json
{
  "id": 4,
  "name": "Luis Perez",
  "document": "20111222333",
  "email": "luis@mail.com",
  "balance": 5000
}
```

**Consultar los productos de un cliente**

```bash
curl -i http://localhost:8081/customers/1/products
```

Respuesta `200 OK`:

```json
[
  {"id":1,"customerId":1,"type":"ACCOUNT","name":"Caja de ahorro","amount":152300.50},
  {"id":2,"customerId":1,"type":"CARD","name":"Visa Gold","amount":500000.00}
]
```

### product-service (puerto 8082)

| Método | Path | Descripción | Respuestas |
|---|---|---|---|
| POST | `/products` | Crea un producto asociado a un `customerId` | 201, 400 |
| GET | `/products` | Lista todos los productos | 200 |
| GET | `/products/customer/{customerId}` | Productos de un cliente | 200 |

**Crear un producto**

```bash
curl -i -X POST http://localhost:8082/products \
  -H "Content-Type: application/json" \
  -d '{"customerId":1,"type":"CARD","name":"Mastercard","amount":300000}'
```

Respuesta `201 Created`:

```json
{
  "id": 5,
  "customerId": 1,
  "type": "CARD",
  "name": "Mastercard",
  "amount": 300000
}
```

Los tipos de producto válidos son `ACCOUNT`, `CARD`, `LOAN` e `INVESTMENT`. El endpoint de productos por cliente devuelve una lista vacía si el cliente no tiene ninguno.

## Repositorio de configuración

Las propiedades externas viven en la carpeta [`config-repo/`](config-repo) de este mismo repositorio, a la que el `config-server` apunta mediante `search-paths`.

| Archivo | Contenido |
|---|---|
| `application.yml` | Configuración común: URL del Eureka Server |
| `customer-service.yml` | Puerto 8081 y datasource H2 |
| `product-service.yml` | Puerto 8082 y datasource H2 |

El nombre de cada archivo coincide con el `spring.application.name` del servicio que lo consume. El Config Server lee únicamente lo que está commiteado y pusheado en la rama `main`.

## Estructura de cada servicio

```
controller/   recibe las peticiones HTTP, sin lógica de negocio
service/      reglas de negocio
repository/   acceso a datos con Spring Data JPA
client/       interfaz Feign (solo en customer-service)
entity/       entidades persistentes
dto/          objetos de entrada y salida de la API
mapper/       conversión entre entidad y DTO con MapStruct
exception/    excepciones propias y manejador global
config/       carga de datos de ejemplo
```

Las entidades no cruzan la frontera del controlador: la API expone y recibe únicamente DTOs. Los errores se traducen a códigos HTTP en un `@RestControllerAdvice` por servicio.
