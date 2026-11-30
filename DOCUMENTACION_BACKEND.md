# Documentación técnica del backend — API Transporte TAI

> **Repositorio:** `GuerraChipana/api_transporte`  
> **Rama documentada:** `docs/auditoria-arquitectura-backend`  
> **Revisión:** 29-11-2026  
> **Alcance:** documentación basada en la inspección estática del código y archivos versionados de esta rama. No representa una prueba de ejecución, pentest ni verificación del entorno desplegado.

## 1. Resumen del sistema

API REST para el Sistema de Transporte Municipal de Túpac Amaru Inca. Administra información de transporte vehicular y usuarios internos. Incluye autenticación local y con Google, JWT de acceso, refresh tokens rotativos, registro persistente de sesiones/dispositivos, permisos por rol, auditoría, reportes Excel, almacenamiento FTP e integración con RENIEC.

La aplicación está organizada como un **monolito modular en capas**: no se observan microservicios independientes en el código revisado.

## 2. Tecnologías

| Área | Tecnología observada |
|---|---|
| Lenguaje/runtime | Java 17 |
| Framework | Spring Boot 3.5.8 |
| API | Spring Web MVC |
| Seguridad | Spring Security, configuración stateless |
| Tokens | JJWT 0.11.5, firma HS256 |
| Persistencia | Spring Data JPA / Hibernate |
| Base de datos | MySQL |
| Validación | Jakarta Bean Validation |
| Contraseñas | BCrypt |
| Auditoría | Spring AOP y mecanismos SQL de auditoría |
| Excel | Alibaba EasyExcel 4.0.3 |
| Archivos | Apache Commons Net FTPClient 3.10.0 |
| Google | Google ID Token |
| Construcción | Maven / Maven Wrapper |
| Contenedor | Docker, Java 17 |
| Pruebas | Spring Boot Test y Spring Security Test |

Las versiones y dependencias exactas están declaradas en `pom.xml`. Hibernate está configurado con `spring.jpa.hibernate.ddl-auto=none`; el esquema se administra fuera de la generación automática de Hibernate.

## 3. Organización del código

Paquete raíz: `com.example.transporte.vehicular.api_transporte`.

| Paquete | Responsabilidad |
|---|---|
| `auth/` | Controlador, DTOs y servicio de login local, Google y renovación de tokens |
| `security/` | Principal de usuario, carga de usuarios y filtro/utilidades JWT |
| `sessions/` | Entidad, repositorio, servicio, DTO y controlador de sesiones |
| `usuarios/` | Usuarios, roles, repositorio, DTOs y servicios administrativos |
| `config/` | SecurityConfig, CORS, excepciones, respuestas, saneamiento, paginación y auditoría |
| `ms_transporte/controllers/` | Endpoints REST de los módulos de transporte |
| `ms_transporte/models/entity/` | Entidades JPA del dominio |
| `ms_transporte/models/dtos/` | DTOs de entrada/salida, paginación y reportes |
| `ms_transporte/repository/` | Repositorios Spring Data JPA |
| `ms_transporte/services/` | Reglas de negocio, reportes, almacenamiento, búsquedas y tareas programadas |
| `src/main/resources/` | Configuración de Spring |
| `src/test/` | Pruebas automatizadas |

## 4. Arquitectura y ciclo de una petición

Flujo habitual:

1. Spring Security recibe la petición y aplica CORS y reglas HTTP.
2. `AuthTokenFilter` procesa el bearer token cuando corresponde.
3. Se construye el contexto de autenticación y se aplican las reglas de autorización.
4. El controlador valida parámetros/DTOs y delega al servicio.
5. El servicio ejecuta reglas de negocio dentro de la transacción correspondiente.
6. Los repositorios JPA consultan o modifican MySQL.
7. El controlador devuelve DTOs y el código HTTP correspondiente.

Responsabilidades:
- **Controller:** contrato HTTP, parámetros, multipart y autorización declarativa.
- **Service:** reglas de negocio, transacciones y coordinación.
- **Repository:** acceso a datos.
- **Entity:** mapeo persistente.
- **DTO:** contrato externo, evitando exponer directamente entidades en los endpoints principales.

## 5. Módulos funcionales

- **Personas:** registro, consulta, actualización, estado, datos de contacto y consulta RENIEC.
- **Vehículos:** placa, tarjeta, motor, marca, color, año, propietarios, imagen y estado.
- **Conductores:** información de conductor, persona vinculada, licencia y asignaciones vehiculares.
- **Asociaciones:** registro, consulta y estado de asociaciones.
- **Empadronamientos:** número de padrón, vehículo, asociación y estado.
- **TUC:** tarjetas únicas de circulación, vigencia, fechas y relación con empadronamiento.
- **Aseguradoras:** catálogo de aseguradoras.
- **Seguros vehiculares:** póliza, vehículo, aseguradora y vigencia.
- **Búsquedas públicas:** consulta por placa o número de padrón, según configuración de seguridad.
- **Reportes:** resumen del dashboard y exportaciones Excel.
- **Usuarios:** administración de cuentas y roles.
- **Sesiones:** consulta y revocación de dispositivos/sesiones y renovación de credenciales.
- **Tareas programadas:** procesos de actualización de vencimientos.

Las reglas de negocio específicas residen en los servicios de cada módulo. Antes de modificar una operación se debe revisar su servicio y repositorio para conservar validaciones y relaciones existentes.

## 6. Autenticación, JWT y refresh tokens

### 6.1 Inicio de sesión

Controlador: `auth/controllers/AuthController.java`  
Servicio: `auth/services/AuthService.java`

| Método | Ruta | Función |
|---|---|---|
| POST | `/api/auth/login` | Autenticación local mediante correo y contraseña |
| POST | `/api/auth/google` | Verificación de Google ID token y autenticación del usuario autorizado |
| POST | `/api/auth/refresh` | Renovación/rotación de access token y refresh token |

En login local se utiliza `AuthenticationManager`. En Google se verifica el ID token con el Client ID configurado, se busca la cuenta por correo y se comprueba su estado. Ambos flujos terminan registrando una sesión persistente.

### 6.2 Access token

`JwtUtils` emite JWT firmado con HS256. Incluye issuer, subject, identificador de usuario, correo, rol, nombre, apellidos, foto, fechas de emisión/expiración y el identificador de sesión como `jti`.

El filtro `AuthTokenFilter` obtiene el bearer token y valida el JWT. El principal se carga mediante las clases de seguridad y la información de usuario almacenada.

### 6.3 Refresh token

El servicio de sesiones:
- Genera un refresh token aleatorio mediante `SecureRandom`.
- Devuelve el valor original al cliente, pero persiste su hash SHA-256.
- Busca el hash vigente al recibir `POST /api/auth/refresh`.
- Rota el refresh token: sustituye el hash por el nuevo y actualiza vencimiento y última actividad.
- Comprueba que el usuario continúe habilitado antes de renovar.
- Revoca una sesión eliminando el hash del refresh token y registrando `revoked_at`.

La duración se configura con `app.jwt.refresh-expiration-ms`, cuyo valor por defecto en código es 2.592.000.000 ms (30 días). El access token usa `app.jwt.expiration-ms`.

**Importante:** el frontend actual guarda access token y refresh token en `localStorage`; la documentación no considera esto equivalente al almacenamiento en cookie HttpOnly. Es una decisión de implementación que puede revisarse como mejora de seguridad.

## 7. Gestión de sesiones y dispositivos

Paquete: `sessions/`.

- `UserSession`: entidad persistente vinculada a `Usuario`.
- `UserSessionRepository`: consulta sesiones por usuario, comprueba vigencia y bloquea la fila del refresh token durante la rotación.
- `UserSessionService`: registro, listado, renovación, verificación y revocación.
- `UserSessionController`: endpoints autenticados.
- `UserSessionResponse`: respuesta resumida de cada sesión.

Al iniciar sesión se registra un UUID de sesión, usuario, user-agent, tipo/nombre de dispositivo, navegador, sistema operativo, IP, fechas de creación/actividad/vencimiento y hash del refresh token.

| Método | Ruta | Función |
|---|---|---|
| GET | `/api/sesiones` | Lista sesiones activas del usuario autenticado |
| DELETE | `/api/sesiones/{sessionId}` | Revoca una sesión perteneciente al usuario autenticado |
| DELETE | `/api/sesiones/otras` | Revoca las demás sesiones y conserva la actual |
| DELETE | `/api/sesiones/actual` | Revoca la sesión asociada al JWT actual |

Las rutas obtienen el usuario desde `@AuthenticationPrincipal`; no reciben un userId arbitrario del cliente. El identificador de sesión se obtiene del `jti` del JWT para las operaciones sobre la sesión actual.

La identificación del dispositivo se infiere a partir del encabezado User-Agent; no constituye una identificación física infalible. La IP registrada es la dirección que ve la aplicación (`request.getRemoteAddr()`), que puede ser la de un proxy si no se configura el tratamiento de cabeceras de proxy de forma confiable.

## 8. Usuarios y roles

Entidad principal: `usuarios/models/entity/Usuario.java`. Roles: `RolUsuario`. La implementación de seguridad expone autoridades con prefijo `ROLE_`.

El controlador de usuarios aplica restricciones por rol en sus operaciones administrativas. Los cambios de permisos deben revisarse tanto en anotaciones `@PreAuthorize` como en `SecurityConfig` y en la protección de rutas del frontend. El backend es la autoridad final de autorización.

## 9. Inventario de endpoints de negocio

Prefijo común: `/api`. La autorización de cada operación depende de las anotaciones del controlador y de las reglas globales de Spring Security.

| Recurso | Rutas/métodos principales | Función |
|---|---|---|
| Aseguradoras | GET colección/detalle; POST; PATCH detalle/estado | CRUD y estado |
| Asociaciones | GET colección/detalle; POST; PATCH detalle/estado | CRUD y estado |
| Búsquedas | POST `/busquedas/por-placa`, `/busquedas/por-padron` | Consulta pública de datos de transporte |
| Conductores | GET colección/detalle; POST; PATCH detalle/estado | CRUD y estado |
| Empadronamientos | GET colección, activos, buscar, estado y detalle; POST; PATCH detalle/estado | Gestión de padrones |
| Personas | GET colección/detalle; POST; PATCH detalle/estado; POST `/personas/reniec` | Gestión y consulta externa |
| Reportes | GET `/reportes/dashboard`; GET `/reportes/excel/{tipo}` | Dashboard y Excel |
| TUC | GET colección, activos, buscar, estado y detalle; POST; PATCH detalle/estado | Gestión de TUC |
| Vehículos | GET colección, activos, buscar, estado y detalle; POST multipart; PATCH multipart/estado | Gestión vehicular |
| Seguros vehiculares | GET colección, activos, buscar, estado y detalle; POST; PATCH detalle/estado | Gestión de pólizas |
| Usuarios | GET colección/detalle; POST; PATCH datos/estado/credenciales | Administración de usuarios |
| Pruebas cron | POST `/test/forzar-vencimientos` | Ejecución manual protegida de tareas de vencimiento |

Los listados paginados utilizan `pagina` (base cero) y `tamano`; los valores por defecto observados en controladores son 50, sujetos a la validación de paginación del proyecto. Para el detalle exacto de permisos y parámetros, consultar el controlador correspondiente.

## 10. Respuestas, validaciones y paginación

- `GlobalResponseHandler` centraliza el envoltorio de respuestas cuando aplica.
- `GlobalExceptionHandler` traduce excepciones a respuestas HTTP.
- Las excepciones de negocio y recurso no encontrado están en `config/exception/custom`.
- `PaginacionHelper` y `PaginacionUtil` centralizan límites y construcción de paginación.
- Los DTOs de entrada usan Jakarta Validation en los endpoints donde se aplica `@Valid`.

El detalle de mensajes de error se mantiene deliberadamente acotado; no se deben incluir trazas, secretos, SQL ni detalles internos en respuestas al cliente.

## 11. Persistencia y migración de sesiones

La aplicación usa MySQL y JPA. La migración versionada está en:

`database/migrations/2026_11_28_create_user_sessions.sql`

La tabla `user_sessions` se relaciona con `user_sistemas(id_user)` y almacena metadatos del dispositivo, fechas, estado de revocación y credenciales de sesión.

**Diferencia que debe tenerse presente:** el SQL de migración versionado en esta rama contiene las columnas base de sesiones, pero la entidad Java actual también mapea `refresh_token_hash` y `refresh_expires_at`. Por tanto, la base de datos utilizada por el despliegue debe incluir esas dos columnas para que el flujo de refresh funcione. Verificar el DDL real antes de recrear o aplicar migraciones; no ejecutar de nuevo una migración sin revisar el estado de la tabla existente.

La configuración JPA tiene `ddl-auto=none`; la aplicación no debe asumirse responsable de completar automáticamente esa diferencia.

## 12. Reportes, Excel y archivos

`ReporteService` centraliza el resumen del dashboard y la exportación Excel. EasyExcel construye libros a partir de DTOs específicos. Las exportaciones consultan entidades y las convierten a DTOs antes de escribir el archivo; para grandes volúmenes puede requerirse procesamiento por lotes/streaming.

`StorageService` utiliza FTP para subir, renombrar y eliminar imágenes. Las credenciales y URL se leen de variables de entorno; no se deben incluir valores reales en documentación ni en commits.

## 13. Configuración e infraestructura

Las propiedades se declaran en `application.properties`. Variables esperadas:

| Variable | Uso |
|---|---|
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexión MySQL |
| `JWT_SECRET` | Clave Base64 para firma JWT |
| `JWT_EXPIRATION` | Duración del access token |
| `JWT_REFRESH_EXPIRATION` | Duración del refresh token; opcional, con default |
| `GOOGLE_CLIENT_ID` | Audiencia del login Google |
| `RENIEC_RUC`, `RENIEC_URL`, `RENIEC_DNI_USER` | Integración RENIEC |
| `FTP_SERVER`, `FTP_PORT`, `FTP_USER`, `FTP_PASS`, `FTP_BASE_URL` | Almacenamiento FTP |

Spring importa opcionalmente `.env.properties` del directorio de ejecución. Nunca subir secretos reales al repositorio.

El Dockerfile construye el artefacto con Maven y ejecuta el JAR sobre Java 17. El puerto configurado por defecto es 8080.

## 14. Pruebas y estado de verificación

La inspección del árbol muestra una prueba de contexto principal en `src/test`; no se debe interpretar como cobertura integral. Esta documentación no ejecutó Maven, no inició la API, no conectó a MySQL ni llamó endpoints del entorno productivo.

Pruebas recomendadas para mantener el sistema:
- login local y Google;
- usuario inactivo y credenciales incorrectas;
- expiración y firma JWT;
- refresh válido, refresh expirado y reutilización de refresh anterior;
- dos renovaciones concurrentes de una misma sesión;
- revocación de sesión actual, ajena y de otras sesiones;
- aislamiento entre usuarios al revocar;
- permisos por rol en controladores;
- paginación en límites inferior/superior;
- reglas de negocio y relaciones de transporte;
- exportaciones Excel con volúmenes representativos.

## 15. Consideraciones de seguridad y mantenimiento

1. Mantener access tokens de vida corta y revisar el almacenamiento del refresh token en el navegador.
2. Evaluar detección explícita de reutilización de refresh tokens; el código observado rota el hash vigente, pero no conserva un historial de tokens consumidos/familias.
3. Configurar correctamente la confianza de proxies antes de utilizar IP para decisiones de seguridad.
4. Probar concurrencia de renovación y revocación.
5. Mantener sincronizados entidad JPA, migraciones SQL y esquema desplegado.
6. Revisar permisos en backend aunque el frontend oculte opciones.
7. No exponer secretos, trazas o detalles internos en errores.
8. Incorporar pruebas de integración y actualizar este documento junto con cambios de endpoints o entidades.

## 16. Glosario

- **Access token:** JWT enviado en el encabezado Authorization para acceder a recursos protegidos.
- **Refresh token:** credencial de larga duración utilizada para emitir nuevos tokens.
- **Rotación:** reemplazo del refresh token anterior por uno nuevo en cada renovación.
- **Sesión:** registro persistente que agrupa usuario, dispositivo, vigencia y hash del refresh token.
- **Revocación:** invalidación de una sesión para impedir nuevas renovaciones y accesos asociados.
- **User-Agent:** encabezado HTTP utilizado para inferir navegador, sistema operativo y tipo de dispositivo.
