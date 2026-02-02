# Sistema de Gestión de Productos y Facturación (Prueba Técnica Full Stack)

Este repositorio contiene una solución completa (Full Stack) para la gestión de productos y facturación, desarrollada como parte de una prueba técnica. El sistema implementa una arquitectura de microservicios robusta con **Spring Boot** en el backend y una interfaz moderna con **Angular 17** en el frontend, todo orquestado mediante **Docker**.

---

## 🚀 Ejecución Rápida (Recomendado)

La forma más sencilla de levantar todo el entorno (Backend, Frontend, Base de Datos y RabbitMQ) es utilizando Docker Compose.

### Requisitos
*   Docker y Docker Compose instalados.

### Pasos
1.  Ubíquese en la raíz de este proyecto (`ppm`).
2.  Ejecute el siguiente comando:
    ```bash
    docker-compose up --build
    ```
3.  Una vez finalizado el arranque, acceda a los servicios:
    *   **Frontend (Aplicación Web):** [http://localhost:4200](http://localhost:4200)
    *   **Backend API:** [http://localhost:8080](http://localhost:8080)
    *   **Swagger UI (Docs):** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
    *   **RabbitMQ Management:** [http://localhost:15672](http://localhost:15672) (User: `guest`, Pass: `guest`)

---

## 🛠️ Backend (Spring Boot)

El backend (`test-back`) implementa una API REST segura y escalable siguiendo una **Arquitectura Hexagonal**.

### Tecnologías Clave
*   **Lenguaje:** Java 17
*   **Framework:** Spring Boot 3.3.1
*   **Seguridad:** Spring Security + JWT (BCrypt para contraseñas).
*   **Base de Datos:** PostgreSQL (Spring Data JPA).
*   **Mensajería:** RabbitMQ (Spring AMQP) para eventos asíncronos.
*   **Documentación:** OpenAPI / Swagger UI.
*   **Calidad:** JaCoCo (>80% cobertura), PITest (Mutation Testing).

### Arquitectura Hexagonal
El código está estructurado en capas estrictas para desacoplar el dominio de la infraestructura:
*   `domain`: Núcleo de la aplicación. Contiene los modelos (`User`, `Product`) y los puertos (interfaces `in` y `out`). No tiene dependencias de frameworks externos.
*   `application`: Contiene los servicios (`UserService`, `ProductService`) que implementan los casos de uso.
*   `infrastructure`: Adaptadores que implementan los puertos.
    *   `adapter.in.web`: Controladores REST.
    *   `adapter.out.persistence`: Repositorios JPA y Entidades.
    *   `security`: Configuración de JWT y Spring Security.
    *   `messaging`: Productores y Consumidores de RabbitMQ.

### Endpoints Principales
*   **Auth:** `POST /auth/login` (Obtener Token).
*   **Usuarios:** `POST /api/users` (Registro público).
*   **Productos:** CRUD completo en `/api/products` (Protegido).
*   **Facturas:** `POST /api/invoices` (Dispara evento a RabbitMQ).

---

## 💻 Frontend (Angular)

El frontend (`test-front`) es una aplicación web desarrollada en **Angular 17** que permite la gestión de productos (CRUD) y la creación de facturas, interactuando con el backend mediante autenticación JWT.

### Tecnologías Utilizadas
*   **Framework:** Angular 17 (Standalone Components)
*   **Lenguaje:** TypeScript
*   **UI Library:** PrimeNG 17 (Table, Dialog, Toast, Card, Menubar, etc.)
*   **Estilos:** SCSS / PrimeFlex
*   **Gestión de Estado/HTTP:** RxJS, HttpClient
*   **Formularios:** Angular Reactive Forms
*   **Contenedorización:** Docker (Multi-stage build con Node.js y Nginx)

### Funcionalidades Implementadas

#### 1. Autenticación y Seguridad
*   **Login:** Interfaz de inicio de sesión que consume el endpoint `/auth/login`.
*   **JWT:** Manejo de tokens JWT (almacenamiento en LocalStorage).
*   **Interceptor:** `AuthInterceptor` inyecta automáticamente el token en los headers de todas las peticiones HTTP.
*   **Guard:** `AuthGuard` protege las rutas privadas, redirigiendo al login si no hay sesión activa.

#### 2. Gestión de Productos (CRUD)
*   **Listado:** Visualización de productos en una tabla paginada.
*   **Creación/Edición:** Formulario reactivo en ventana modal para agregar o modificar productos.
*   **Eliminación:** Confirmación de seguridad antes de borrar un registro.
*   **Feedback:** Notificaciones tipo "Toast" para operaciones exitosas o errores.

#### 3. Facturación
*   **Creación de Facturas:** Interfaz Maestro-Detalle para seleccionar un cliente y agregar múltiples productos.
*   **Cálculos en Tiempo Real:** Cálculo automático de subtotales y total general.
*   **Integración de Eventos:** Al guardar, envía la data al backend para disparar el evento `InvoiceCreated` (Colas).
*   **Impresión:** Funcionalidad para imprimir la factura o guardarla como PDF desde el navegador.

#### 4. Interfaz de Usuario (UI/UX)
*   **Dashboard:** Panel de control principal con accesos directos.
*   **Navegación:** Barra de menú superior responsive.
*   **Diseño Responsive:** Adaptable a dispositivos móviles y escritorio.

---

## 📖 Guía de Uso Paso a Paso

### 1. Iniciar Sesión (Credenciales por Defecto)
El sistema crea automáticamente un usuario administrador al iniciar.
*   **Usuario:** `admin`
*   **Contraseña:** `admin`

> **Nota:** El frontend no dispone de pantalla de registro. Si desea crear usuarios adicionales, debe hacerlo directamente a través de la API:
> *   `POST http://localhost:8080/api/users`
> *   Body: `{"username": "nuevo", "password": "123", "email": "nuevo@test.com", "role": "USER"}`

### 2. Gestionar Productos
*   Ingrese al sistema y navegue a la sección de **Productos**.
*   Cree algunos productos de prueba (ej. "Laptop", Precio: 1000, Stock: 10).

### 3. Crear Factura (Prueba de Colas)
*   Navegue a **Facturación**.
*   Seleccione un cliente y agregue los productos creados.
*   Al guardar:
    1.  El Frontend envía la factura al Backend.
    2.  El Backend publica un evento `InvoiceCreated` en RabbitMQ.
    3.  Un consumidor asíncrono recibe el evento y **descuenta el stock** de los productos automáticamente.
    4.  Verifique en la lista de productos que el stock ha disminuido.

---

## ✅ Cumplimiento de Requisitos

| Requisito | Estado | Implementación |
| :--- | :--- | :--- |
| **API CRUD Producto** | ✅ Completado | Backend REST + Frontend Angular. |
| **Autenticación JWT** | ✅ Completado | Login, Guards e Interceptores. Usuario por defecto `admin`. |
| **Base de Datos** | ✅ Completado | PostgreSQL contenerizado. |
| **Frontend Angular** | ✅ Completado | Angular 17 + PrimeNG + Docker. |
| **Colas (Eventos)** | ✅ Completado | RabbitMQ integrado para actualización de stock. |
| **Calidad de Código** | ✅ Completado | Arquitectura limpia, Tests, Cobertura >80%. |
