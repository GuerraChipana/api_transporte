# 🚀 OPTIMIZACIONES IMPLEMENTADAS - EMPADRONAMIENTOS

## ⚠️ Problemas Originales Detectados
1. **Riesgo Doble N+1 Query Problem**: El `DtoEmpadronamientoResponse` solicitaba propiedades internas tanto del `Vehiculo` como de la `Asociacion`. Esto causaba 2 consultas adicionales a la BD por cada empadronamiento listado.
2. **Carencia de Paginación**: Las solicitudes recuperaban el 100% de la tabla, penalizando la memoria del servidor de aplicaciones (Spring Boot).
3. **Bloqueos de Auditoría (AOP)**: El no manejar correctamente las transacciones en los métodos `GET` corría el riesgo de bloquear el guardado de logs de la base de datos (Error 500).
4. **Respuestas no escalables**: Se entregaba una lista sin formato estándar, complicando el renderizado asíncrono en React.

---

## ✅ Soluciones Definitivas Implementadas

### 1. **Carga Ansiosa Inteligente con `@EntityGraph`**
- **Ajuste**: Se configuró `@EntityGraph(attributePaths = {"vehiculo", "asociacion"})`.
- **Impacto**: Spring Data JPA ahora construye un `LEFT OUTER JOIN` optimizado que carga todo en un solo viaje, solucionando el N+1 y manteniendo el cálculo de `COUNT` nativo sin errores SQL.

### 2. **Implementación de DTO de Paginación Estandarizado (`PaginaResponse<T>`)**
- **Ajuste**: Se mutó el retorno `List<DtoEmpadronamientoResponse>` hacia `PaginaResponse<DtoEmpadronamientoResponse>`.
- **Beneficio**: Payload optimizado y provisto con la metadata exacta necesaria para que los componentes UI paginables de Frontend funcionen (`totalPaginas`, `paginaActual`, etc).

### 3. **Configuración de Transacciones para Entornos Auditados**
- **Ajuste**: Liberación de los métodos de lectura transaccionales. Se evitó el parámetro `readOnly` para mantener la libre operación del `AuditoriaAspect`.

### 4. **Índices Alineados (ASC)**
Se generaron comandos SQL para instruir a la base de datos a crear índices de tipo "Forward Scan", alineados con el `Sort.by(DESC)` y `ASC` del ORM:
```sql
CREATE INDEX idx_empa_numero ON empadronamientos(n_empadronamiento);
CREATE INDEX idx_empa_vehiculo ON empadronamientos(id_vehiculo);
CREATE INDEX idx_empa_asociacion ON empadronamientos(id_asociacion);
CREATE INDEX idx_empa_estado ON empadronamientos(estado);
CREATE INDEX idx_empa_estado_id ON empadronamientos(estado, id_empa ASC);

🔧 Resumen de Cambios en el Código
Repository (EmpadronamientoRepository.java)
✅ Integración de @EntityGraph.

✅ Migración total a variables de tipo Page<T> e inclusión de clase Pageable.

✅ Consulta de texto adaptada para castear variables numéricas (N° de Padrón) CAST(e.numEmpadronamiento AS string).

Service (EmpadronamientoService.java)
✅ Conservación robusta de reglas de negocio cruzadas (Ej: TUC Repository activo validando bajas).

✅ Modificación de retorno e instanciación de wrappers.

Controller (EmpadronamientoController.java)
✅ Acoplamiento del TableToolbar de frontend vía variables opcionales: @RequestParam(defaultValue = "0").

📝 Cómo Usar los Nuevos Endpoints
Listar Empadronamientos (Página 1, 50 registros por defecto)
Bash
curl "http://localhost:8080/api/empadronamientos"
Listado Paginado Específico
Bash
curl "http://localhost:8080/api/empadronamientos?pagina=1&tamano=20"
Buscar por Nro de Padrón, Placa o Asociación
Bash
curl "http://localhost:8080/api/empadronamientos/buscar?termino=ABC-123"