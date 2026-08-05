# 🚀 OPTIMIZACIONES IMPLEMENTADAS - SEGUROS VEHICULARES

## ⚠️ Problemas Originales Detectados
1. **Tiempo de carga excesivo**: Problema de rendimiento causado por el N+1 Query Problem al listar los Seguros (Hibernate hacía una consulta extra por cada Vehículo y por cada Aseguradora adjunta).
2. **Falta de Paginación**: Se traía el historial completo de pólizas a memoria simultáneamente, lo que no escala para entornos de producción.
3. **Errores 500 (Conflicto de Auditoría)**: El uso de `@Transactional(readOnly = true)` bloqueaba el `AuditoriaAspect` (que requiere hacer `SET @app_user_id = X` a nivel de motor).
4. **JSON Sobrecargado**: El Payload enviado al frontend devolvía los metadatos complejos y basura de la interfaz `PageImpl` genérica de Spring.

---

## ✅ Soluciones Definitivas Implementadas

### 1. **Eliminación del N+1 Query Problem con `@EntityGraph`**
- **Ajuste**: Se decoraron las consultas del Repositorio con `@EntityGraph(attributePaths = {"aseguradora", "vehiculo"})`.
- **Impacto**: Hibernate ahora hace un único y eficiente `LEFT OUTER JOIN` trayendo el seguro, su vehículo y su aseguradora en 1 sola consulta SQL a la base de datos.
- **Sin Errores `COUNT`**: A diferencia de `JOIN FETCH`, `@EntityGraph` es 100% compatible con la auto-generación de consultas de paginación (`Pageable`).

### 2. **Implementación de Paginación Limpia (DTO Genérico)**
- **Ajuste**: Los métodos de listado se adaptaron para devolver `PaginaResponse<DtoVehiSeguResponse>`.
- **Beneficio**: El frontend ahora recibe un objeto perfectamente estructurado con `contenido`, `paginaActual`, `totalElementos` y `totalPaginas`, facilitando el renderizado de la tabla.

### 3. **Transacciones Adaptadas a Triggers de Auditoría**
- **Ajuste**: Se eliminó explícitamente el parámetro `(readOnly = true)` en los métodos `GET` del servicio.
- **Beneficio**: Se restauró la capacidad del trigger de MySQL y del AOP de Spring para auditar quién realiza las lecturas y modificaciones sin colapsar la transacción.

### 4. **Índices de Base de Datos Creados**
Se añadieron índices clave directamente en MySQL para evitar "Full Table Scans":
```sql
CREATE INDEX idx_vseg_poliza ON vehiculo_seguros(n_poliza);
CREATE INDEX idx_vseg_vehiculo ON vehiculo_seguros(id_vehiculo);
CREATE INDEX idx_vseg_aseguradora ON vehiculo_seguros(id_aseguradora);
CREATE INDEX idx_vseg_estado ON vehiculo_seguros(estado);
CREATE INDEX idx_vseg_estado_id ON vehiculo_seguros(estado, id_vehseg DESC);

🔧 Resumen de Cambios en el Código
Repository (VehiculoSeguroRepository.java)
✅ Reemplazo de consultas estándar por @EntityGraph.

✅ Integración de parámetros Pageable para búsquedas por término (Póliza, Placa o Aseguradora) y listados.

Service (VehiculoSeguroService.java)
✅ Eliminación de readOnly = true.

✅ Implementación de métodos envoltorio para el formato PaginaResponse<>.

Controller (VehiculoSeguroController.java)
✅ Integración de @RequestParam con valores por defecto (pagina = 0, tamano = 50) para compatibilidad universal con el Frontend.

📝 Cómo Usar los Nuevos Endpoints
Listar Seguros (Página 1, 50 registros por defecto)
Bash
curl "http://localhost:8080/api/vehiculos-seguros"
Listar Seguros navegando (ej. página 2, 10 registros)
Bash
curl "http://localhost:8080/api/vehiculos-seguros?pagina=1&tamano=10"
Listar solo activos
Bash
curl "http://localhost:8080/api/vehiculos-seguros/activos"
Buscar por Póliza, Placa o Nombre de Aseguradora
Bash
curl "http://localhost:8080/api/vehiculos-seguros/buscar?termino=POL-123"
⚠️ Consideraciones Importantes (Para Frontend)
1. Nueva Estructura JSON:
El frontend debe actualizar el consumo del servicio, ya que la data llega encapsulada:

JSON
{
  "success": true,
  "data": {
    "contenido": [
      {
        "id_vehseg": 1,
        "numPoliza": "POL-12345",
        "estado": 1,
        "vehiculo": { "placa": "A0-9689" },
        "aseguradora": { "aseguradora": "MAPFRE" }
      }
    ],
    "paginaActual": 0,
    "tamanoPagina": 50,
    "totalElementos": 300,
    "totalPaginas": 6,
    "ultimaPagina": false
  }
}
2. Listados para Modales/Selects:
Al igual que en el módulo de vehículos, si se requiere llenar un <select> con pólizas, se debe consumir el endpoint /activos pasándole un tamano alto y extrayendo únicamente el array contenido.
Ejemplo: GET /api/vehiculos-seguros/activos?pagina=0&tamano=1000