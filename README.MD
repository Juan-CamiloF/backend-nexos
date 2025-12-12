# Prueba técnica Desarrollador Java Backend NEXOS

## Backend

### Tecnologías

Java, Springboot y Postgresql.

### Versions

Springboot version: 3.4.5

Java version: 17

### Instrucciones

Clone the repository

```bash
git clone https://github.com/Juan-CamiloF/backend-nexos.git
```

Backend y base de datos juntos

```bash
cd backend-nexos
docker compose up --build -d
```

Base de datos

```bash
cd backend-nexos
docker compose up --build -d db
```

Backend

```bash
cd backend-nexos
docker compose up --build backend
```

### URLS

Swagger: [http://localhost:8080/swagger-ui/](http://localhost:8080/swagger-ui/)

Jacoco: [http://localhost:63342/backend/target/site/jacoco/index.html](http://localhost:63342/backend/target/site/jacoco/index.html)

### Estructura de paquetes

```text
📂 backend
├── 📂 config
│   └── 📂 swagger
├── 📂 controller
├── 📂 dto
│   ├── 📂 request
│   └── 📂 response
├── 📂 entity
├── 📂 exception
├── 📂 mapper
├── 📂 repository
├── 📂 service
│   ├── 📂 impl
│   └── 📂 validator
└── 📂 util
    ├── 📂 constants
    ├── 📂 converters
    └── 📂 enums
```

### Postman
 
```shell
backend-nexos.postman_collection.json
```

### Jacoco Report
![img.png](img.png)

### Documentación Flujo de operaciones – Backend Nexos

#### Módulo: CARD

1. **Crear tarjeta** (`POST /card/number`)
   - Enviar nombre del propietario y tipo de tarjeta (crédito o débito).
   - Se genera una nueva tarjeta con número único.

2. **Activar tarjeta** (`POST /card/enroll`)
   - Enviar el número de la tarjeta generada.
   - La tarjeta queda activa para realizar operaciones.

3. **Desactivar tarjeta** (`DELETE /card/delete`)
   - Enviar el número de tarjeta a bloquear.
   - La tarjeta queda inactiva y no puede realizar operaciones.

4. **Recargar saldo** (`POST /card/balance`)
   - Enviar el número de tarjeta y el monto a recargar.
   - Se actualiza el saldo disponible de la tarjeta.

5. **Consultar tarjeta** (`GET /card/balance/{numberCard}`)
   - Se obtiene la información de la tarjeta y su saldo actual.

6. **Consultar transacciones de la tarjeta** (`GET /card/transactions/{numberCard}`)
   - Se obtienen todas las transacciones asociadas a la tarjeta.

---

#### Módulo: TRANSACTION

1. **Compra** (`POST /transaction/purchase`)
   - Enviar número de tarjeta, monto y descripción de la compra.
   - Se realiza la transacción y se descuenta el saldo de la tarjeta.

2. **Anulación de transacción** (`POST /transaction/voiding`)
   - Enviar la información de la transacción a anular.
   - Se revierte el monto al saldo de la tarjeta y se marca como anulada.

3. **Consultar transacción** (`GET /transaction/{transactionId}`)
   - Se obtiene la información de la transacción específica y la tarjeta asociada.
