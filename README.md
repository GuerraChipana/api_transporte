# 🚍 API de Gestión de Transporte Vehicular  
**Municipalidad Distrital de Túpac Amaru Inca**

Sistema backend desarrollado con **Spring Boot** para la gestión integral del **transporte vehicular**, orientado a optimizar los procesos administrativos de la municipalidad. La aplicación expone una **API REST segura**, modular y escalable, diseñada para integrarse perfectamente con el frontend del sistema.

## 📌 Objetivo del Proyecto

Proveer una plataforma tecnológica centralizada que permita:
* Administrar información de **personas**, **vehículos** y **conductores**.
* Controlar **empadronamientos** y vigencia de las **TUC** (Tarjeta Única de Circulación).
* Gestionar **usuarios, roles y autenticación**.
* Garantizar **seguridad, trazabilidad y control de accesos**.
* Automatizar procesos mediante **tareas programadas (cron jobs)**.

## 🚀 Stack Tecnológico

* **Framework Principal:** Java 17+ / Spring Boot 3
* **Base de Datos:** MySQL (Gestión mediante Spring Data JPA / Hibernate)
* **Seguridad:** Spring Security + JWT (JSON Web Tokens)
* **Despliegue y CI/CD:** Docker, GitHub Actions y Fly.io
* **Herramientas de Construcción:** Maven

## 🏗️ Arquitectura y Patrones

La aplicación sigue una **arquitectura en capas (N-Tier)**, separando claramente las responsabilidades para facilitar el mantenimiento como backend de un entorno Full-Stack:

* **Controllers (`/controllers`):** Puntos de entrada de la API REST.
* **Services (`/services`):** Lógica de negocio principal y validaciones.
* **Repositories (`/repository`):** Capa de acceso a datos utilizando interfaces de JPA.
* **Models (`/models`):** * **Entities (`/entity`):** Mapeo de tablas de la base de datos relacional.
    * **DTOs (`/dtos`):** Objetos de transferencia para estructurar respuestas y peticiones.
* **Configuraciones Transversales (`/config`):** * **Seguridad:** Filtros personalizados y configuración centralizada.
    * **Auditoría:** Registro de acciones y trazabilidad mediante Spring AOP (`AuditoriaAspect`).
    * **Manejo de Excepciones:** Control global de errores con `@ControllerAdvice` y respuestas estandarizadas (`ErrorResponse`).

## 🛠️ Instalación y Configuración Local

Sigue estos pasos para levantar el entorno de desarrollo:

1.  **Clonar el repositorio:**
    ```bash
    git clone [URL_DE_TU_REPOSITORIO]
    cd api-transporte
    ```

2.  **Configurar Variables de Entorno:**
    Crea o modifica el archivo `.env.properties` o `application.properties` en `src/main/resources` para configurar las credenciales de tu base de datos MySQL y la clave secreta de JWT:
    ```properties
    spring.datasource.url=jdbc:mysql://localhost:3306/tu_base_de_datos
    spring.datasource.username=tu_usuario
    spring.datasource.password=tu_contraseña
    jwt.secret=tu_clave_secreta_super_segura
    ```

3.  **Compilar y Ejecutar:**
    Puedes usar el wrapper de Maven incluido en el proyecto:
    ```bash
    ./mvnw clean install
    ./mvnw spring-boot:run
    ```

## 🐳 Despliegue (Docker & Fly.io)

El proyecto está preparado para la nube. Cuenta con un `Dockerfile` optimizado y un archivo `fly.toml` configurado. Además, las integraciones continuas están gestionadas mediante GitHub Actions (`fly-deploy.yml`), permitiendo un despliegue automatizado hacia Fly.io en cada push a la rama principal.
