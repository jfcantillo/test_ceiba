# BTG Funds API

Proyecto completo en **Java 21 + Spring Boot 3 + MongoDB** para la prueba técnica de Back End.

## Qué resuelve

La API implementa:

- Suscribirse a un nuevo fondo
- Cancelar una suscripción actual
- Ver historial de transacciones
- Enviar notificación por email o SMS según preferencia del usuario
- Autenticación y autorización con JWT
- Diseño NoSQL con MongoDB
- Pruebas unitarias
- Plantilla base de despliegue con AWS CloudFormation

## Reglas de negocio implementadas

- Saldo inicial del cliente: **COP 500.000**
- Cada transacción tiene identificador único
- Cada fondo tiene monto mínimo de vinculación
- Al cancelar una suscripción, el valor de vinculación retorna al cliente
- Si no hay saldo suficiente se retorna:
  - `No tiene saldo disponible para vincularse al fondo <Nombre del fondo>`

## Stack

- Java 21
- Spring Boot 3
- Spring Security
- MongoDB
- JWT
- JUnit 5 + Mockito
- Maven

## Estructura del proyecto

```text
src/main/java/com/btg/funds
├── config
├── controller
├── domain
├── dto
├── exception
├── repository
├── security
└── service
```

## Modelo NoSQL

### Colección `funds`
```json
{
  "_id": "1",
  "name": "FPV_BTG_PACTUAL_RECAUDADORA",
  "minimumAmount": 75000,
  "category": "FPV",
  "active": true
}
```

### Colección `clients`
```json
{
  "_id": "client-id",
  "fullName": "Jaime Fernando Cantillo",
  "email": "jaime@mail.com",
  "phone": "3001234567",
  "notificationPreference": "EMAIL",
  "balance": 500000,
  "roles": ["ROLE_CLIENT"],
  "activeFunds": [
    {
      "fundId": "1",
      "fundName": "FPV_BTG_PACTUAL_RECAUDADORA",
      "amount": 75000,
      "openedAt": "2025-06-20T10:00:00Z"
    }
  ]
}
```

### Colección `transactions`
```json
{
  "_id": "uuid",
  "clientId": "client-id",
  "clientName": "Jaime Fernando Cantillo",
  "fundId": "1",
  "fundName": "FPV_BTG_PACTUAL_RECAUDADORA",
  "type": "OPEN",
  "amount": 75000,
  "createdAt": "2025-06-20T10:00:00Z",
  "notificationChannel": "EMAIL",
  "notificationTarget": "jaime@mail.com"
}
```

## Cómo ejecutar localmente

### 1. Levantar MongoDB con Docker
```bash
docker run -d --name mongo-btg -p 27017:27017 mongo:7
```

### 2. Ejecutar la aplicación
```bash
mvn spring-boot:run
```

### 3. Base URL
```text
http://localhost:8080
```

## Endpoints principales

### Auth

#### Registro
```http
POST /api/v1/auth/register
Content-Type: application/json
```

```json
{
  "fullName": "Jaime Fernando Cantillo",
  "email": "jaime@example.com",
  "phone": "3001234567",
  "password": "Password123*",
  "notificationPreference": "EMAIL"
}
```

#### Login
```http
POST /api/v1/auth/login
Content-Type: application/json
```

```json
{
  "email": "jaime@example.com",
  "password": "Password123*"
}
```

### Fondos
```http
GET /api/v1/funds
Authorization: Bearer <token>
```

### Suscribirse
```http
POST /api/v1/subscriptions/subscribe
Authorization: Bearer <token>
Content-Type: application/json
```

```json
{
  "fundId": "1"
}
```

### Cancelar
```http
POST /api/v1/subscriptions/cancel
Authorization: Bearer <token>
Content-Type: application/json
```

```json
{
  "fundId": "1"
}
```

### Perfil
```http
GET /api/v1/clients/me
Authorization: Bearer <token>
```

### Historial
```http
GET /api/v1/transactions/me
Authorization: Bearer <token>
```

## Seguridad aplicada

- JWT Bearer Token
- BCrypt para hash de contraseñas
- Roles:
  - `ROLE_CLIENT`
  - `ROLE_ADMIN`
- Variables sensibles por environment variables
- Validación de entrada
- Manejador global de excepciones

## Variables de entorno

```bash
export MONGODB_URI=mongodb://localhost:27017/btg_funds
export JWT_SECRET=change-me-change-me-change-me-change-me-change-me
export JWT_EXPIRATION_MS=86400000
```

## Pruebas

```bash
mvn test
```

## SQL - respuesta de la parte 2

Consulta solicitada:
> Obtener los nombres de los clientes que tienen inscrito algún producto disponible solo en las sucursales que visitan.

```sql
SELECT DISTINCT c.nombre, c.apellidos
FROM Cliente c
JOIN Inscripcion i
  ON i.idCliente = c.id
WHERE EXISTS (
    SELECT 1
    FROM Disponibilidad d
    WHERE d.idProducto = i.idProducto
)
AND NOT EXISTS (
    SELECT 1
    FROM Disponibilidad d
    WHERE d.idProducto = i.idProducto
      AND NOT EXISTS (
          SELECT 1
          FROM Visitan v
          WHERE v.idCliente = c.id
            AND v.idSucursal = d.idSucursal
      )
);
```

## CloudFormation

En la carpeta `infra/cloudformation` se incluye una plantilla base para desplegar:

- ECS Fargate service
- Load Balancer
- Security Groups
- ECR image parameter
- Variables para MongoDB y JWT

## Mejoras futuras

- Integración real con SES/SNS
- OpenAPI / Swagger
- Dockerfile y docker-compose
- Cobertura de pruebas más amplia
- Auditoría y trazabilidad avanzada