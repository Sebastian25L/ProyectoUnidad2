# hotel-reservas-backend

Backend del sistema de gestión hotelera HotelReservas. Desarrollado con Spring Boot 3 y MySQL como parte del proyecto de la materia.

**Autor:** Lanche Sebastian  
**Stack:** Java 17, Spring Boot 3.2.5, Spring Data JPA, MySQL, Maven

---

## ¿Qué hace este proyecto?

Es una API REST para administrar un hotel. Permite gestionar clientes, habitaciones, reservas y usuarios del sistema. Cada módulo tiene sus endpoints para crear, consultar, actualizar y eliminar registros.

---

## Requisitos para correrlo

- Java 17
- Maven 3.8+
- WampServer corriendo con MySQL en `localhost:3306`

---

## Cómo instalarlo

**1. Clonar el repositorio**

```bash
git clone https://github.com/TU_USUARIO/hotel-reservas-backend.git
cd hotel-reservas-backend
```

**2. Crear la base de datos**

Abrir phpMyAdmin en `http://localhost/phpmyadmin`, ir a la pestaña SQL y pegar todo el contenido del archivo `database/hotel_reservas.sql`. Ejecutar.

Eso crea las tablas y carga los datos de prueba.

**3. Configurar la conexión**

Editar `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hotel_reservas?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=
```

Si WampServer tiene contraseña en MySQL, ponerla ahí. Por defecto viene vacía.

**4. Ejecutar**

```bash
cd backend
mvn spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

---

## Documentación

Con el servidor corriendo, abrir en el navegador:

```
http://localhost:8080/swagger-ui.html
```

Desde ahí se pueden probar todos los endpoints directamente.

---

## Endpoints

### Clientes `/api/clientes`

```
GET    /api/clientes               lista todos
GET    /api/clientes?estado=activo filtra por estado
GET    /api/clientes/{id}          busca por id
GET    /api/clientes/buscar?termino=Carlos  busca por nombre
POST   /api/clientes               crea uno nuevo
PUT    /api/clientes/{id}          actualiza
PATCH  /api/clientes/{id}/estado   activa o desactiva
DELETE /api/clientes/{id}          elimina
```

### Habitaciones `/api/habitaciones`

```
GET    /api/habitaciones                    lista todas
GET    /api/habitaciones?estado=disponible  filtra por estado
GET    /api/habitaciones?tipo=Suite         filtra por tipo
GET    /api/habitaciones/disponibles        solo disponibles
GET    /api/habitaciones/{id}               busca por id
POST   /api/habitaciones                    crea una nueva
PUT    /api/habitaciones/{id}               actualiza
PATCH  /api/habitaciones/{id}/estado        cambia estado
DELETE /api/habitaciones/{id}               elimina
```

### Reservas `/api/reservas`

```
GET    /api/reservas                        lista todas
GET    /api/reservas?estado=confirmada      filtra por estado
GET    /api/reservas?clienteId=1            filtra por cliente
GET    /api/reservas/{id}                   busca por id
GET    /api/reservas/hoy                    check-in y check-out del dia
GET    /api/reservas/ingresos               total de ingresos
POST   /api/reservas                        crea una nueva
PUT    /api/reservas/{id}                   actualiza
PATCH  /api/reservas/{id}/estado            cambia estado
DELETE /api/reservas/{id}                   elimina
```

### Usuarios `/api/usuarios`

```
GET    /api/usuarios              lista todos
GET    /api/usuarios?rol=admin    filtra por rol
GET    /api/usuarios/{id}         busca por id
POST   /api/usuarios/login        login
POST   /api/usuarios              crea uno nuevo
PUT    /api/usuarios/{id}         actualiza
PATCH  /api/usuarios/{id}/estado  activa o desactiva
DELETE /api/usuarios/{id}         elimina
```

### Reportes `/api/reportes`

```
GET /api/reportes/resumen                        resumen general en JSON
GET /api/reportes/habitaciones-disponibles       habitaciones disponibles en JSON
GET /api/reportes/habitaciones-disponibles/xml   lo mismo en XML
```

---

## Ejemplos de JSON

**Crear cliente**
```json
{
  "nombre": "Laura",
  "apellido": "Torres",
  "email": "laura.torres@email.com",
  "telefono": "+51 999 888 777",
  "documento": "55566677",
  "tipoDocumento": "DNI",
  "nacionalidad": "Peruana"
}
```

**Crear habitacion**
```json
{
  "numero": "501",
  "tipo": "Suite",
  "piso": 5,
  "capacidad": 2,
  "precioPorNoche": 400.0,
  "descripcion": "Suite con vista al mar",
  "amenidades": "WiFi,TV,Jacuzzi,Minibar"
}
```

**Crear reserva**
```json
{
  "clienteId": 1,
  "habitacionId": 3,
  "fechaIngreso": "2026-07-10",
  "fechaSalida": "2026-07-13",
  "observaciones": "Piso alto preferido"
}
```

**Login**
```json
{
  "usuario": "admin",
  "password": "admin123"
}
```

---

## Codigos de respuesta

| Codigo | Cuando se devuelve |
|--------|--------------------|
| 200 | consulta o actualizacion exitosa |
| 201 | registro creado |
| 204 | eliminado correctamente |
| 400 | campos invalidos o faltantes |
| 404 | el recurso no existe |
| 409 | conflicto: email duplicado, habitacion no disponible, etc. |
| 500 | error interno del servidor |

---

## Estructura de carpetas

```
backend/
├── database/
│   └── hotel_reservas.sql
├── src/main/java/com/hotelreservas/
│   ├── config/         configuracion de CORS y Swagger
│   ├── controller/     endpoints REST
│   ├── dto/            clases de transferencia de datos
│   ├── entity/         entidades JPA (tablas)
│   ├── exception/      manejo de errores
│   ├── repository/     acceso a base de datos
│   └── service/        logica del negocio
└── src/main/resources/
    ├── application.properties
    └── application-example.properties
```

---

## Base de datos

El archivo `database/hotel_reservas.sql` crea 4 tablas:

- `clientes` — huespedes del hotel
- `habitaciones` — habitaciones disponibles con tipo y precio
- `reservas` — reservas que relacionan un cliente con una habitacion
- `usuarios` — usuarios del sistema con roles (admin, recepcionista, cliente)

Los datos de prueba ya estan incluidos en el script.
