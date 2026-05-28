# Heladeria Spring

Proyecto equivalente al punto de venta Python de la carpeta `PYTHON`, pero con:

- Spring Boot 3.2
- Conexion Oracle JDBC para usar la base creada desde Oracle SQL Developer
- RabbitMQ
- Apache Camel
- Interfaz web servida por Spring Boot

## Requisitos

- JDK 17
- Spring Tools for Eclipse / Spring Tool Suite
- Maven disponible en STS
- RabbitMQ iniciado en `localhost:5672`
- Base Oracle con el DDL `../Script final.ddl` y datos de `../Llenar.sql`
- Wallet Oracle en `C:/Users/stefy/Documents/Wallet_OracleHr`

## Importar en Spring Tools

1. Abre Spring Tools for Eclipse.
2. Usa `File > Import > Maven > Existing Maven Projects`.
3. Selecciona la carpeta `heladeria-spring`.
4. Espera a que Maven descargue dependencias.
5. Ejecuta `HeladeriaApplication.java` como `Spring Boot App`.
6. Abre `http://localhost:8080`.

## Configuracion

La conexion toma valores de `src/main/resources/application.properties`.
Puedes cambiarlos ahi o usar variables de entorno:

```text
ORACLE_JDBC_URL=jdbc:oracle:thin:@oracleHr_high?TNS_ADMIN=C:/Users/stefy/Documents/Wallet_OracleHr
ORACLE_USER=HR
ORACLE_PASSWORD=DbPass_2024?
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USER=guest
RABBITMQ_PASSWORD=guest
```

## Flujo del sistema

La pantalla `Venta` hace lo mismo que el flujo principal de Tkinter:

1. Selecciona cajero.
2. Valida password usando el ID del empleado.
3. Registra cliente.
4. Agrega productos del menu.
5. Permite personalizar un sundae.
6. Cobra en efectivo o tarjeta.
7. Guarda `CUSTOMERS`, `PAYMENT`, `CASH` o `CARD`, `TICKET`, `ORDER_ITEM` y `SUNDAE`.
8. Publica un evento RabbitMQ con Apache Camel.

La pantalla `Tickets` consulta tickets guardados y permite borrarlos usando el ID del gerente, igual que el Python.

La pantalla `CRUD` permite hacer altas, bajas, cambios y consultas desde la interfaz web para tiendas, clientes, empleados y productos. Tambien existen endpoints REST en `/api/crud/...` para crear, consultar, actualizar y eliminar registros de las tablas principales.

## Endpoints principales

```text
GET    /api/employees
GET    /api/menu
GET    /api/sundaes?menuItemId=401
POST   /api/sales
GET    /api/tickets
DELETE /api/tickets/{id}?managerId=101
```

CRUD:

```text
/api/crud/stores
/api/crud/customers
/api/crud/employees
/api/crud/payments
/api/crud/cash
/api/crud/cards
/api/crud/menu-items
/api/crud/tickets
/api/crud/order-items
/api/crud/sundaes
```

## RabbitMQ y Camel

Camel publica estos eventos:

- `venta.creada` en cola `heladeria.ventas`
- `ticket.eliminado` en cola `heladeria.tickets`

Las rutas estan en:

```text
src/main/java/com/besitosdenuez/heladeria/config/MessagingRoutes.java
```
