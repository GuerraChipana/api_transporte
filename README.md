# 🚍 API de Gestión de Transporte Vehicular  
**Municipalidad Distrital de Túpac Amaru Inca**

Sistema backend desarrollado con **Spring Boot** para la gestión integral del **transporte vehicular**, orientado a optimizar los procesos administrativos de la Municipalidad Distrital de Túpac Amaru Inca.  
La aplicación expone una **API REST segura**, modular y escalable, cumpliendo buenas prácticas de arquitectura y desarrollo empresarial.

---

## 📌 Objetivo del Proyecto

Proveer una plataforma tecnológica que permita:

- Administrar información de **personas**, **vehículos** y **conductores**
- Controlar **empadronamientos** y **vigencia vehicular**
- Gestionar **usuarios, roles y autenticación**
- Garantizar **seguridad, trazabilidad y control de accesos**
- Automatizar procesos mediante **tareas programadas (cron jobs)**

---

## 🏗️ Arquitectura

La aplicación sigue una **arquitectura en capas**, separando claramente responsabilidades:

- **Controller**: Exposición de endpoints REST
- **Service**: Lógica de negocio
- **Repository**: Acceso a datos mediante JPA
- **DTOs**: Transferencia y validación de datos
- **Entity**: Modelo de persistencia
- **Config**: Seguridad, auditoría y excepciones

---

## 📂 Estructura del Proyecto

```text
src
 └── main
     └── java
         └── com.example.transporte.vehicular.api_transporte
             ├── config
             │   ├── audit
             │   │   └── AuditoriaAspect.java
             │   ├── exception
             │   │   ├── custom
             │   │   │   ├── NegocioException.java
             │   │   │   └── RecursoNoEncontradoException.java
             │   │   ├── ErrorResponse.java
             │   │   └── GlobalExceptionHandler.java
             │   └── SecurityConfig.java
             │
             ├── ms_transporte
             │   ├── controllers
             │   │   ├── PersonaController.java
             │   │   └── TestCronController.java
             │   ├── models
             │   │   ├── dtos
             │   │   │   ├── persona
             │   │   │   └── vehiculo
             │   │   └── entity
             │   ├── repository
             │   └── services
             │
             ├── usuarios
             │   ├── auth
             │   │   ├── controllers
             │   │   └── security
             │   ├── controllers
             │   ├── models
             │   ├── repository
             │   └── service
             │
             └── ApiTransporteApplication.java
```

## 🔐 Seguridad

Autenticación basada en JSON Web Tokens (JWT)

Filtro de seguridad personalizado

Gestión de roles y estados de usuario

Configuración centralizada con Spring Security

---

🧾 Auditoría

El sistema incorpora un mecanismo de auditoría transversal mediante Spring AOP, permitiendo:

Registro de acciones relevantes del sistema

Trazabilidad de operaciones

Separación de la lógica de auditoría de la lógica de negocio

---

⚠️ Manejo de Excepciones

Manejo global de errores con @ControllerAdvice

Excepciones personalizadas para reglas de negocio y recursos inexistentes

Respuestas de error estandarizadas mediante ErrorResponse


---

⏰ Tareas Programadas (Cron Jobs)

Ejecución automática de procesos internos

Implementación mediante @Scheduled

Servicio dedicado para la gestión de tareas programadas

---
