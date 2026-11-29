# Documentación técnica del backend — API Transporte Vehicular

> **Fuente de esta documentación:** revisión estática del código de `main`, del script SQL `database.db` versionado y del DDL actualizado de `munitai_transporte_oficial` compartido por el usuario en esta conversación.
> **Rama de documentación:** `docs/auditoria-arquitectura-backend`.
> **Estado:** documentación de arquitectura y comportamiento observado. No equivale a una prueba de ejecución ni a una auditoría de seguridad certificada.
> **Importante:** el DDL actualizado compartido por el usuario se toma como referencia más reciente del esquema desplegado, pero todavía no está incorporado como archivo del repositorio ni fue contrastado mediante conexión directa a MySQL.

## 1. Propósito y alcance funcional

Backend REST para la gestión administrativa del transporte vehicular de la Municipalidad Distrital de Túpac Amaru Inca. Centraliza la información de personas, vehículos, conductores, asociaciones, empadronamientos, Tarjetas Únicas de Circulación (TUC), aseguradoras y seguros vehiculares. También incorpora autenticación, gestión de usuarios, consultas externas a RENIEC, almacenamiento de imágenes por FTP, auditoría y tareas programadas de vencimientos.

## 2. Stack tecnológico

| Componente | Tecnología observada |
|---|---|
| Lenguaje | Java 17 |
| Framework | Spring Boot 3.5.8 |
| API | Spring Web MVC / REST |
| Seguridad | Spring Security, autenticación stateless y JWT |
| JWT | JJWT 0.11.5, firma HS256 |
| Persistencia | Spring Data JPA / Hibernate |
| Base de datos | MySQL, Connector/J |
| Validación | Jakarta Bean Validation |
| Contraseñas | BCryptPasswordEncoder |
| Auditoría | Spring AOP + variables de sesión MySQL + triggers |
| Excel | Alibaba EasyExcel 4.0.3 |
| Archivos | Apache Commons Net FTPClient 3.10.0 |
| Integración externa | Google ID Token y RESTTemplate para servicio/proxy RENIEC |
| Build | Maven / Maven Wrapper |
| Contenedores | Dockerfile multi-stage, Java 17 |
| Tests | Spring Boot Test y Spring Security Test |

Las dependencias y versiones se encuentran en `pom.xml`. El proyecto declara `spring.jpa.hibernate.ddl-auto=none`: Hibernate no debe crear ni actualizar automáticamente el esquema de base de datos.

## 3. Estructura del código

Paquete raíz:
`com.example.transporte.vehicular.api_transporte`

- `ApiTransporteApplication.java`: arranque de Spring Boot, habilita tareas programadas y registra un `RestTemplate`.
- `auth/`: controladores, DTOs y servicio de login local y Google.
- `config/`: configuración de Spring Security, manejo global de excepciones, saneamiento/deserialización, respuestas, utilidades y auditoría AOP.
- `security/`: implementación de UserDetails, carga de usuarios y filtro/utilidades JWT.
- `usuarios/`: entidad y enum de roles, DTOs, repositorio, servicio y controlador de usuarios.
- `ms_transporte/controllers/`: endpoints REST del dominio de transporte.
- `ms_transporte/models/entity/`: entidades JPA.
- `ms_transporte/models/dtos/`: DTOs de entrada/salida, paginación y reportes.
- `ms_transporte/repository/`: repositorios Spring Data JPA.
- `ms_transporte/services/`: lógica de negocio, consultas, reportes, almacenamiento y cron jobs.
- `src/main/resources/application.properties`: configuración por variables de entorno.
- `src/test/`: actualmente se observa una clase de prueba de contexto de Spring.

## 4. Arquitectura y flujo de una petición

La organización es una arquitectura en capas (monolito modular; no se observan despliegues independientes por módulo):

1. **Controller:** recibe HTTP, parámetros, archivos o DTOs; aplica autorización con `@PreAuthorize`.
2. **Service:** implementa reglas de negocio, transacciones, coordinación de repositorios e integraciones.
3. **Repository:** interfaces JPA para persistencia y consultas derivadas/JPQL.
4. **Entity:** mapeo de tablas y relaciones.
5. **DTO:** contratos HTTP; se evita exponer entidades directamente en la mayoría de los endpoints.
6. **Config transversal:** seguridad, excepciones, respuestas, saneamiento, paginación y auditoría.

Flujo habitual: HTTP → filtro JWT → autorización Spring Security / método → Controller → Service → Repository → MySQL → DTO → respuesta HTTP.

## 5. Módulos funcionales

### 5.1 Autenticación y seguridad

- `POST /api/auth/login`: login con correo y contraseña a través de `AuthenticationManager`.
- `POST /api/auth/google`: recibe un ID token de Google, lo verifica contra el Client ID configurado y busca un usuario previamente autorizado por correo.
- `AuthService`: crea el JWT propio de la aplicación después de autenticar al usuario.
- `JwtUtils`: firma y valida tokens.
- `AuthTokenFilter`: extrae `Authorization: Bearer <token>`, valida el JWT y carga el usuario desde la base de datos.
- `UserDetailsImpl`: expone identidad, contraseña, estado y autoridad `ROLE_<rol>`.
- `SecurityConfig`: configura BCrypt, CORS, filtro JWT y política stateless.

La respuesta actual `JwtResponse` contiene `token` y `type=Bearer`. No se encontró un DTO de refresh token ni un endpoint de renovación/cierre de sesión.

### 5.2 Usuarios y roles

Entidad `Usuario` sobre `user_sistemas`. Roles definidos en `RolUsuario`: `superadministrador`, `administrador`, `moderador`, `asistente`.

El controlador `/api/usuarios` permite listar y consultar usuarios (superadministrador/administrador), crear (superadministrador), actualizar (superadministrador), cambiar estado (superadministrador) y cambiar las propias credenciales (usuario autenticado). Las contraseñas nuevas se codifican con BCrypt.

### 5.3 Transporte

- **Personas:** datos personales, estado, domicilio, contacto, foto y consulta RENIEC.
- **Vehículos:** placa, tarjeta, motor, marca, color, año, propietarios y conductores asignados; imagen opcional.
- **Conductores:** persona asociada, licencia, vigencia, categoría, restricciones, grupo sanguíneo y vehículos.
- **Asociaciones:** nombre, documento y estado.
- **Empadronamientos:** número, vehículo, asociación y estado.
- **TUC:** número/año, empadronamiento, fechas y estado de vigencia.
- **Aseguradoras:** catálogo de aseguradoras.
- **Seguros vehiculares:** vehículo, aseguradora, póliza y vigencia.
- **Búsquedas:** consulta pública por placa o número de padrón.
- **Reportes:** resumen de dashboard y exportaciones Excel.
- **Cron jobs:** actualización periódica de vencimientos de TUC y seguros.

Reglas de negocio relevantes observadas en servicios: se validan duplicados y estados activos en altas/actualizaciones; la asignación de conductores valida que los vehículos existan y estén activos; el servicio de empadronamientos consulta TUCs para proteger reglas relacionadas con vehículos empadronados. Revisar siempre el servicio correspondiente antes de cambiar estas reglas.

## 6. Inventario de endpoints REST observados

Todos los endpoints usan el prefijo `/api`. La autorización indicada es la anotación encontrada en el controlador; además aplica la configuración global de Spring Security.

| Base / recurso | Método y ruta | Función | Acceso observado |
|---|---|---|---|
| auth | POST `/auth/login` | Login local | Público |
| auth | POST `/auth/google` | Login Google | Público |
| usuarios | GET `/usuarios` | Listar | Superadministrador / administrador |
| usuarios | GET `/usuarios/{id}` | Obtener | Superadministrador / administrador |
| usuarios | POST `/usuarios` | Crear | Superadministrador |
| usuarios | PATCH `/usuarios/cambio-credencial` | Cambiar credenciales propias | Autenticado |
| usuarios | PATCH `/usuarios/cambiar-estado/{id}` | Activar/desactivar | Superadministrador |
| usuarios | PATCH `/usuarios/{id}` | Actualizar | Superadministrador |
| aseguradoras | GET `/aseguradoras`, `/{id}` | Listar / detalle | Autenticado |
| aseguradoras | POST `/aseguradoras`, PATCH `/{id}`, PATCH `/{id}/estado` | Crear / actualizar / estado | Superadministrador / administrador |
| asociaciones | GET `/asociaciones`, `/{id}` | Listar / detalle | Autenticado |
| asociaciones | POST `/asociaciones`, PATCH `/{id}`, PATCH `/{id}/estado` | Crear / actualizar / estado | Superadministrador / administrador |
| búsquedas | POST `/busquedas/por-placa`, `/por-padron` | Buscar por placa o padrón | Público por configuración global |
| conductores | GET `/conductores`, `/{id}` | Listar / detalle | Autenticado |
| conductores | POST `/conductores`, PATCH `/{id}`, PATCH `/{id}/estado` | Crear / actualizar / estado | Superadministrador / administrador |
| empadronamientos | GET `/empadronamientos`, `/activos`, `/buscar`, `/estado/{estado}` | Listados paginados | Autenticado |
| empadronamientos | GET `/empadronamientos/{id}` | Detalle | Autenticado |
| empadronamientos | POST `/empadronamientos`, PATCH `/{id}`, PATCH `/{id}/estado` | Crear / actualizar / estado | Superadministrador / administrador |
| personas | POST `/personas/reniec` | Consultar RENIEC | Superadministrador / administrador |
| personas | GET `/personas`, `/{id}` | Listar / detalle | Autenticado |
| personas | POST `/personas`, PATCH `/{id}`, PATCH `/{id}/estado` | Crear / actualizar / estado | Superadministrador / administrador |
| reportes | GET `/reportes/dashboard` | Resumen | Autenticado |
| reportes | GET `/reportes/excel/{vehiculos,conductores,empadronamientos,personas,asociaciones,aseguradoras,tucs,vehiculos-seguros}` | Exportar Excel | Superadministrador / administrador |
| test | POST `/test/forzar-vencimientos` | Ejecutar manualmente cron jobs | Superadministrador |
| TUC | GET `/tucs`, `/activos`, `/buscar`, `/estado/{estado}` | Listados paginados | Autenticado |
| TUC | GET `/tucs/{id}` | Detalle | Autenticado |
| TUC | POST `/tucs`, PATCH `/{id}`, PATCH `/{id}/estado` | Crear / actualizar / estado | Superadministrador / administrador |
| vehículos | POST `/vehiculos` | Crear con multipart e imagen opcional | Superadministrador / administrador |
| vehículos | GET `/vehiculos`, `/activos`, `/buscar`, `/estado/{estado}`, `/{id}` | Consultas paginadas / detalle | Autenticado |
| vehículos | PATCH `/vehiculos/{id}` | Actualizar multipart e imagen opcional | Superadministrador / administrador |
| vehículos | PATCH `/vehiculos/{id}/estado` | Cambiar estado | Superadministrador / administrador |
| seguros | GET `/vehiculos-seguros`, `/activos`, `/buscar`, `/estado/{estado}`, `/{id}` | Consultas paginadas / detalle | Autenticado |
| seguros | POST `/vehiculos-seguros`, PATCH `/{id}`, PATCH `/{id}/estado` | Crear / actualizar / estado | Superadministrador / administrador |

En listados paginados se usan parámetros `pagina` (por defecto 0) y `tamano` (por defecto 50). Los endpoints que no llevan paginación explícita pueden devolver listas completas.

## 7. Modelo de datos y relaciones

Entidades/tablas principales observadas:

| Tabla | Entidad | Relaciones principales |
|---|---|---|
| `user_sistemas` | Usuario | Rol enum; cuenta de acceso |
| `personas` | Persona | Propietarios de vehículos; identidad de conductores |
| `vehiculos` | Vehiculo | Muchos-a-uno con propietario 1 y propietario 2; muchos-a-muchos con conductores |
| `conductores` | Conductor | Muchos-a-uno con persona |
| `conductor_vehiculo` | Relación JPA | Tabla puente conductor/vehículo |
| `asociaciones` | Asociacion | Uno-a-muchos lógico con empadronamientos |
| `empadronamientos` | Empadronamiento | Muchos-a-uno con vehículo y asociación |
| `tuc` | Tuc | Muchos-a-uno con empadronamiento |
| `aseguradoras` | Aseguradora | Uno-a-muchos lógico con seguros |
| `vehiculo_seguros` | VehiculoSeguro | Muchos-a-uno con vehículo y aseguradora |
| `auditoria` | Tabla SQL | Historial de INSERT/UPDATE/DELETE registrado por triggers |

El archivo `database.db` del repositorio es un script SQL de creación de tablas y triggers, pese a su extensión `.db`; no es un volcado binario de una base de datos. El DDL más reciente compartido por el usuario describe el esquema `munitai_transporte_oficial`, con tablas InnoDB/utf8mb4, claves foráneas e índices adicionales de consulta. Este DDL actualizado es la referencia de esquema utilizada para las observaciones de esta sección; no debe confundirse con el SQL antiguo todavía versionado en el repositorio.

### Diferencias entre el SQL versionado y el DDL actualizado

- `user_sistemas`: el DDL actualizado sí incluye `foto_url`, `proveedor_auth`, `google_id`, `two_factor_secret` e `is_two_factor_enabled`. También permite `contrasena` NULL, define `foto_url` como `VARCHAR(500)` y agrega índice único para `google_id`. Por tanto, las advertencias anteriores sobre ausencia de columnas Google/foto y contraseña obligatoria quedan corregidas para el esquema actualizado que compartiste.
- `vehiculos`: el DDL actualizado incluye índices para placa, estado, propietarios, marca y el compuesto `(estado, id_vehi)`; algunos se solapan con índices únicos o índices anteriores.
- `empadronamientos`: incluye índices para número, estado y `(estado, id_empa)`.
- `tuc`: incluye índices para número, año, estado y `(estado, id_tuc)`.
- `vehiculo_seguros`: incluye índices para póliza, vehículo, aseguradora, estado y `(estado, id_vehseg)`; algunos índices de FK parecen duplicar índices previos.
- `auditoria`: sus columnas JSON se muestran como `LONGTEXT` con `CHECK (json_valid(...))`, compatible con almacenar JSON validado.

Estas diferencias sugieren que el `database.db` del repositorio está desactualizado frente al DDL que compartiste. Conviene versionar el esquema actual (idealmente mediante migraciones SQL incrementales y reproducibles) para que el repositorio sea la fuente de verdad.

### Auditoría SQL

Los triggers guardan usuario, tabla, id del registro, operación y valores JSON anteriores/nuevos. La aplicación establece la variable de sesión MySQL `@app_user_id` desde `AuditoriaAspect` antes de llamadas a repositorios. El aspecto omite el seteo en transacciones read-only. El comportamiento depende de que la variable se establezca en la misma conexión física que ejecuta la operación SQL; debe probarse con el pool de conexiones y el transaction manager reales.

## 8. Configuración e infraestructura

### Variables de entorno requeridas/esperadas

- `CORS_ALLOWED_ORIGINS`
- `DB_URL`, `DB_USER`, `DB_PASSWORD`
- `JWT_SECRET`, `JWT_EXPIRATION`
- `GOOGLE_CLIENT_ID`
- `RENIEC_RUC`, `RENIEC_URL`, `RENIEC_DNI_USER`
- `FTP_SERVER`, `FTP_PORT`, `FTP_USER`, `FTP_PASS`, `FTP_BASE_URL`

Spring importa opcionalmente `.env.properties` desde el directorio de ejecución. No se documentan valores secretos.

### Docker y ejecución

El Dockerfile construye con Maven sobre OpenJDK 17 y ejecuta el JAR sobre Eclipse Temurin 17 JRE Alpine. Expone el puerto 8080. El proceso de build del Dockerfile usa `-DskipTests`.

### Elementos de despliegue no encontrados en el árbol revisado

Aunque el README menciona Fly.io, `fly.toml` y GitHub Actions, en el árbol de archivos de `main` revisado no se encontraron esos archivos ni workflows bajo `.github/workflows`. Verificar si el despliegue está configurado fuera de este repositorio o si la documentación quedó desactualizada.

## 9. Autenticación: comportamiento actual y evaluación inicial

### Flujo actual

1. El cliente envía correo y contraseña a `POST /api/auth/login`, o un Google ID token a `POST /api/auth/google`.
2. El backend autentica/valida la identidad.
3. `JwtUtils` emite un JWT HS256 con issuer `municipalidad-distrital-backend`, subject con el usuario, claims `uid`, `correo`, `rol`, `nombre`, `apellidos`, `foto`, timestamps `iat/exp` y un `jti` aleatorio.
4. El cliente envía el JWT en `Authorization: Bearer`.
5. `AuthTokenFilter` valida firma/expiración, obtiene el subject y vuelve a cargar el usuario en base de datos para construir el contexto de seguridad.

### Refresh token

**No se encontró implementación de refresh token en el código revisado.** No aparecen endpoint, DTO, entidad/repositorio de sesiones, almacenamiento de hashes, rotación, detección de reutilización ni revocación. El sistema actual tiene JWT de acceso y no un ciclo completo de sesión renovable.

### Hallazgos que requieren atención

1. **Estado de cuenta en peticiones JWT:** `AuthTokenFilter` crea manualmente la autenticación tras cargar `UserDetails`, pero no comprueba explícitamente `isEnabled()` ni otros estados de cuenta antes de establecer el contexto. El login local y Google hacen controles distintos. Hay que probar si un usuario desactivado conserva acceso con un JWT previamente emitido; la ruta de filtro sugiere riesgo.
2. **Sin revocación de JWT:** el `jti` se genera, pero no se consulta en una lista de revocación. Un JWT robado podría utilizarse hasta expirar, salvo que el usuario ya no pueda cargarse/autenticarse por otra condición.
3. **Duración configurada como int:** `jwtExpirationMs` usa `int`. Conviene usar una duración tipada o `long`, validar valores al iniciar y definir una expiración explícita adecuada.
4. **Claims con datos personales:** revisar si correo, nombre, apellidos y URL de foto necesitan estar en cada token. Un JWT firmado no está cifrado; sus claims son legibles por quien lo posea.
5. **Validación Google:** el código valida el ID token y audience, pero debe revisarse explícitamente la condición `email_verified`, el tratamiento de cuentas enlazadas y la política para cambios de correo.
6. **Gestión de sesiones:** no hay evidencia de cierre de sesión, cierre de todas las sesiones, lista de dispositivos o revocación por cambio de contraseña.
7. **Manejo del filtro:** las excepciones se registran y se continúa la cadena. Debe verificarse que una autenticación inválida nunca deje un contexto previo establecido y que las respuestas 401/403 sean consistentes.
8. **CORS y cookies:** CORS permite credenciales, aunque el JWT se envía por Authorization en el código actual. Al introducir refresh tokens en cookies, definir SameSite, Secure, HttpOnly, CSRF y orígenes permitidos cuidadosamente.

### Diseño recomendado (pendiente de aprobación e implementación)

- JWT de acceso de vida corta.
- Refresh token opaco, aleatorio y de alta entropía; almacenar en BD solo su hash, nunca el valor en claro.
- Asociar cada refresh token a usuario, sesión/dispositivo, expiración, creación, último uso, revocación y familia de rotación.
- Rotación en cada renovación y detección de reutilización de un refresh token ya consumido; revocar la familia ante reutilización.
- Endpoints explícitos de refresh, logout de sesión actual y logout global.
- Revocar sesiones al desactivar usuario, cambiar contraseña, cambiar permisos críticos o completar una recuperación de cuenta.
- Si el cliente es navegador, preferir refresh token en cookie HttpOnly + Secure + SameSite apropiado; el access token debe mantenerse en memoria cuando sea viable. Evitar guardar tokens de larga vida en localStorage.
- Validar issuer, expiración, firma, algoritmo esperado y claims necesarios. No aceptar algoritmos alternativos.
- Añadir pruebas automatizadas de expiración, renovación concurrente, replay, logout, usuario desactivado y cambio de contraseña.

## 10. Doble factor (2FA)

La entidad Java `Usuario` contiene `two_factor_secret` y `is_two_factor_enabled`, y el script SQL `database.db` también declara esos campos. Sin embargo, no se encontró flujo de enrolamiento, verificación, recuperación, DTOs, endpoints ni validación 2FA en login. Por tanto, **2FA no está implementado funcionalmente**.

Recomendación: primero completar y probar el ciclo de sesión/refresh. Después, si el riesgo y la operación lo justifican, implementar TOTP (aplicación autenticadora) con secreto cifrado en reposo, códigos de recuperación de un solo uso hasheados, enrolamiento con confirmación antes de activar, rate limiting y auditoría. El botón de configuración en frontend solo debe aparecer cuando el backend soporte el flujo real. No tratar un booleano en la tabla como protección efectiva.

## 11. Riesgos, inconsistencias y deuda técnica identificados

- **SQL versionado desactualizado:** el DDL actualizado compartido por el usuario sí contiene las columnas Google/foto y los campos 2FA; la discrepancia identificada corresponde al archivo `database.db` antiguo que sigue en el repositorio. No debe considerarse un defecto del esquema desplegado sin contrastarlo.
- **Contraseña Google:** el DDL actualizado permite `contrasena` NULL, coherente con cuentas autenticadas mediante Google. Falta revisar las restricciones y validaciones del flujo de alta/enlace de cuentas para asegurar que las cuentas LOCAL sí exijan contraseña.
- **Correo Persona:** el DDL actualizado permite `personas.correo` NULL, pero la entidad Java lo declara `nullable=false`; verificar si JPA exige un valor en las operaciones y si la base real contiene filas con correo nulo.
- **Tamaño correo Usuario:** el DDL actualizado declara `correo VARCHAR(100)`; la entidad Java se observó con `length=120`. Ajustar uno de los dos para que el contrato sea consistente.
- **Índices potencialmente redundantes:** el DDL actualizado contiene índices que pueden solaparse con claves únicas o índices de claves foráneas (por ejemplo, vehículo por placa/propietarios y seguro por vehículo/aseguradora). Confirmar con `SHOW INDEX` y `EXPLAIN` sobre consultas reales antes de eliminar o agregar índices.
- **Relación Conductor–Vehículo:** la entidad declara la tabla puente con join columns `id_vehiculo` y `id_conductor`; el SQL define `id_conductor` y `id_vehiculo`, consistente en nombres, pero revisar el orden/constraints al aplicar migraciones.
- **Auditoría:** el aspecto usa pointcut de repositorios y una variable de sesión; probar que el aspecto corre antes de las operaciones y que no hay fuga de `@app_user_id` entre conexiones reutilizadas.
- **Cron TUC:** el comentario indica medianoche + 1 minuto, pero la expresión actual `16 52 16 * * *` ejecuta a las 16:52:16. Confirmar si es horario temporal.
- **Listados sin paginación:** personas, conductores, aseguradoras, asociaciones y usuarios exponen listas completas; reportes Excel usan `findAll()`. Revisar volúmenes y consumo de memoria.
- **Tests:** solo se encontró una prueba básica de contexto; hacen falta pruebas de servicios, controladores, seguridad, JWT, reglas de negocio e integración con MySQL.
- **README:** instrucciones de configuración y despliegue no reflejan exactamente las claves de `application.properties` y mencionan archivos de Fly/GitHub Actions no presentes en el árbol inspeccionado.
- **Errores de carga:** el mensaje del manejador de tamaño máximo indica 20 MB, mientras `application.properties` fija 10 MB.

## 12. Plan de trabajo sugerido

1. Incorporar el DDL actualizado al repositorio como esquema de referencia o migraciones versionadas; contrastarlo con `SHOW CREATE TABLE` del entorno real y reconciliarlo con entidades JPA.
2. Añadir pruebas de caracterización del login actual (local y Google), roles, cuentas desactivadas y expiración JWT.
3. Corregir y probar el control de estado de usuario en el filtro JWT.
4. Diseñar e implementar refresh token rotativo y revocable en una rama de trabajo separada.
5. Añadir logout de sesión actual y global, invalidación ante cambio de contraseña/estado y pruebas de replay.
6. Evaluar e implementar TOTP 2FA con enrolamiento, recuperación y rate limiting.
7. Documentar el contrato de API y mantener este archivo actualizado junto con cada cambio.

## 13. Alcance y limitaciones de esta documentación

Esta documentación se elaboró mediante inspección estática de los archivos versionados. No se ejecutó la aplicación, no se conectó a una base de datos real, no se verificaron variables de entorno ni servicios externos, no se probaron endpoints HTTP y no se comprobó el estado de despliegues externos. Las conclusiones sobre runtime deben validarse con pruebas en un entorno controlado.
