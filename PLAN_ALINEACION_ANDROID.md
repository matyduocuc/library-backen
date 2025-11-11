# Plan de Alineación Microservicios ↔ App Android LibreAI Users

## 1. Decisiones de Diseño y Convenciones

### 1.1 Identificadores
- **Decisión**: Usar `String` (UUID) en lugar de `Long` para IDs en respuestas JSON
- **Razón**: Compatibilidad con sistemas distribuidos y mejor para Android
- **Implementación**: Mantener `Long` en persistencia, convertir a `String` en DTOs
- **Formato**: UUID v4 en formato estándar (ej: `"550e8400-e29b-41d4-a716-446655440000"`)

### 1.2 Fechas y Horarios - Política Detallada

#### Decisión Principal
- **Estándar**: ISO-8601 en UTC para todas las fechas en JSON
- **Razón**: Compatibilidad universal, fácil parsing en Android, sin ambigüedad de zona horaria

#### Formatos Específicos

**Fechas (solo fecha, sin hora)**:
- **Formato**: `yyyy-MM-dd`
- **Ejemplo**: `"2024-03-15"`
- **Uso**: `fechaPrestamo`, `fechaDevolucion`, `fechaVencimiento`
- **Tipo Kotlin**: `String` (no `LocalDate` en JSON)
- **Serialización**: `LocalDate` → `String` en DTOs

**Instantes (fecha + hora)**:
- **Formato**: `yyyy-MM-dd'T'HH:mm:ss'Z'` (UTC)
- **Ejemplo**: `"2024-03-15T14:30:00Z"`
- **Uso**: `fechaCreacion`, `fechaEnvio`, `fechaLectura`, `timestamp` (errores)
- **Tipo Kotlin**: `String` (no `LocalDateTime` o `Instant` en JSON)
- **Serialización**: `LocalDateTime`/`Instant` → `String` en DTOs, siempre en UTC

**Timestamps de Error**:
- **Formato**: `yyyy-MM-dd'T'HH:mm:ss'Z'`
- **Ejemplo**: `"2024-03-15T14:30:00Z"`
- **Uso**: Campo `timestamp` en `ErrorResponseDTO`

#### Reglas de Implementación

1. **Persistencia**: Mantener tipos originales (`LocalDate`, `LocalDateTime`, `Instant`) en entidades JPA
2. **DTOs**: Convertir a `String` con formato ISO-8601
3. **Zona Horaria**: 
   - Siempre UTC en respuestas JSON
   - Configurar `Jackson` con `ObjectMapper.setTimeZone(TimeZone.getTimeZone("UTC"))`
   - Usar `@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")` si necesario
4. **Parsing en Android**: Usar `LocalDate.parse()` y `Instant.parse()` que soportan ISO-8601 nativamente
5. **Evitar**: 
   - Epoch milliseconds en JSON
   - Zonas horarias locales
   - Formatos custom

#### Ejemplos de Conversión

**Java (Backend)**:
```java
// LocalDate → String
LocalDate fecha = LocalDate.now();
String fechaStr = fecha.toString(); // "2024-03-15"

// LocalDateTime → String (UTC)
LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
String instantStr = now.format(DateTimeFormatter.ISO_INSTANT); // "2024-03-15T14:30:00Z"
```

**Kotlin (Android)**:
```kotlin
// String → LocalDate
val fecha = LocalDate.parse("2024-03-15")

// String → Instant
val instant = Instant.parse("2024-03-15T14:30:00Z")
```

#### Validaciones
- Rechazar fechas en formato no ISO-8601 con `VALIDATION_ERROR`
- Validar rangos lógicos (ej: `fechaDevolucion >= fechaPrestamo`)
- Documentar timezone en OpenAPI schema

### 1.3 Nomenclatura JSON
- **Convención**: camelCase para todos los campos JSON
- **Ejemplos**: 
  - `fechaDevolucion` (no `fecha_devolucion`)
  - `portadaUrl` (no `portada_url`)
  - `usuarioId` (no `usuario_id`)

### 1.4 Enums
- **Decisión**: Strings en minúscula, valores estables
- **Ejemplos**:
  - Estados préstamo: `"pendiente"`, `"activo"`, `"vencido"`, `"devuelto"`, `"cancelado"`
  - Roles: `"admin"`, `"bibliotecario"`, `"usuario"`
  - Tipos notificación: `"email"`, `"in_app"`, `"sms"`

### 1.5 Nullability y Campos Opcionales
- **Regla**: Documentar explícitamente nullability en OpenAPI
- **Defaults**: Proporcionar valores por defecto en backend cuando sea posible
- **Campos opcionales frecuentes**: Marcar como `nullable: true` en schema

### 1.6 Tipos Numéricos
- **Int**: Cantidades, contadores (stock, disponibles, renovaciones)
- **Long**: Solo para timestamps internos (no en JSON)
- **BigDecimal/String**: Precios/montos si aplica (formato decimal)

## 2. Contratos API Estándar

### 2.1 Versionado
- **Prefijo**: `/api/v1/` en todas las rutas
- **Ejemplos**:
  - `/api/v1/usuarios`
  - `/api/v1/libros`
  - `/api/v1/prestamos`
  - `/api/v1/notificaciones`
  - `/api/v1/informes`

### 2.2 Paginación (Modelo Canónico)
```json
{
  "page": 0,
  "pageSize": 20,
  "total": 150,
  "totalPages": 8,
  "items": [...]
}
```
- **Default pageSize**: 20
- **Parámetros query**: `?page=0&pageSize=20`
- **Orden**: Estable y documentado por endpoint

### 2.3 Modelo de Error Canónico
```json
{
  "timestamp": "2024-03-15T14:30:00Z",
  "path": "/api/v1/libros/123",
  "code": "NOT_FOUND",
  "message": "Libro no encontrado",
  "details": "El libro con ID 123 no existe en el sistema",
  "fieldErrors": [
    {
      "field": "isbn",
      "message": "El ISBN ya está registrado"
    }
  ]
}
```

### 2.4 Códigos de Error Estándar y Catálogo Completo

#### Códigos Base (HTTP Status Mapping)
| Código | HTTP Status | Descripción | Cuándo Usar |
|--------|-------------|-------------|-------------|
| `VALIDATION_ERROR` | 400 | Errores de validación de entrada | Campos inválidos, formato incorrecto |
| `UNAUTHENTICATED` | 401 | Token inválido o ausente | JWT expirado, malformado, ausente |
| `FORBIDDEN` | 403 | Sin permisos para la operación | Rol insuficiente, recurso protegido |
| `NOT_FOUND` | 404 | Recurso no existe | ID no encontrado, endpoint inexistente |
| `CONFLICT` | 409 | Conflicto de estado o duplicado | Stock insuficiente, préstamo activo, duplicado |
| `DOMAIN_RULE_VIOLATION` | 422 | Violación de regla de negocio | Transición de estado inválida, regla de negocio |
| `TOO_MANY_REQUESTS` | 429 | Rate limit excedido | Demasiadas requests por minuto |
| `SERVICE_UNAVAILABLE` | 503 | Servicio temporalmente no disponible | Microservicio caído, timeout |
| `INTERNAL_ERROR` | 500 | Error interno del servidor | Excepción no manejada, error de sistema |

#### Códigos Específicos por Dominio

**Usuarios**:
- `EMAIL_YA_REGISTRADO` (409): Email duplicado en registro
- `RUT_YA_REGISTRADO` (409): RUT duplicado
- `USUARIO_INACTIVO` (422): Usuario desactivado intenta operación

**Libros**:
- `ISBN_YA_EXISTE` (409): ISBN duplicado
- `STOCK_INSUFICIENTE` (409): No hay ejemplares disponibles
- `ISBN_INVALIDO` (400): Formato ISBN incorrecto (10/13 dígitos)

**Préstamos**:
- `PRESTAMO_ACTIVO_DUPLICADO` (409): Usuario ya tiene préstamo activo del mismo libro
- `PRESTAMO_NO_RENOVABLE` (422): Préstamo no puede renovarse (vencido, devuelto, límite alcanzado)
- `PRESTAMO_YA_DEVUELTO` (422): Intento de devolver préstamo ya devuelto
- `TRANSICION_ESTADO_INVALIDA` (422): Cambio de estado no permitido

**Notificaciones**:
- `EMAIL_ENVIO_FALLIDO` (422): Error al enviar email (simulado)

**General**:
- `IDEMPOTENCY_KEY_INVALIDA` (400): Formato de Idempotency-Key inválido
- `PAGINACION_INVALIDA` (400): Parámetros de paginación fuera de rango

### 2.5 Idempotencia
- **Header**: `Idempotency-Key: <uuid>`
- **Endpoints sensibles**: Crear préstamo, devolución, renovación
- **Comportamiento**: Retornar misma respuesta si se repite request con misma key

### 2.6 Localización
- **Mensajes base**: Español
- **Códigos**: Estables para que Android muestre textos propios
- **Ejemplo**: `code: "STOCK_INSUFICIENTE"` → Android muestra "No hay ejemplares disponibles"

## 3. Informe de Gaps: App Android vs Microservicios Actuales

### 3.1 Análisis de Diferencias por Dominio

#### Usuarios
| Campo Android Esperado | Estado Actual | Gap | Resolución Propuesta |
|------------------------|--------------|-----|---------------------|
| `id: String` (UUID) | `id: Long` | ❌ Tipo incompatible | Convertir a String en DTO |
| `rol: String` | `roles: List<String>` | ⚠️ Estructura diferente | Exponer `rol` principal como String |
| `fechaCreacion: String` (ISO-8601) | `fechaCreacion: LocalDateTime` | ❌ Formato y tipo | Serializar como ISO-8601 UTC |
| `activo: Boolean` | `activo: Boolean` | ✅ Compatible | Mantener |
| Paginación en listados | Sin paginación | ❌ Falta funcionalidad | Implementar `PageResponseDTO` |

#### Libros
| Campo Android Esperado | Estado Actual | Gap | Resolución Propuesta |
|------------------------|--------------|-----|---------------------|
| `id: String` (UUID) | `id: Long` | ❌ Tipo incompatible | Convertir a String en DTO |
| `autor: String` | `autor: AutorDTO` (objeto) | ⚠️ Estructura diferente | Exponer como String (nombre completo) |
| `categoria: String` | `categoria: CategoriaDTO` (objeto) | ⚠️ Estructura diferente | Exponer como String (nombre) |
| `stock: Int` | `cantidadTotal: Integer` | ⚠️ Nombre diferente | Renombrar a `stock` |
| `disponibles: Int` | `cantidadDisponible: Integer` | ⚠️ Nombre diferente | Renombrar a `disponibles` |
| `anio: Int` | `anioPublicacion: Integer` | ⚠️ Nombre diferente | Renombrar a `anio` |
| Filtros query string | Solo POST `/buscar` | ⚠️ Método diferente | Agregar filtros GET con query params |
| Paginación | Sin paginación | ❌ Falta funcionalidad | Implementar paginación |

#### Préstamos
| Campo Android Esperado | Estado Actual | Gap | Resolución Propuesta |
|------------------------|--------------|-----|---------------------|
| `id: String` (UUID) | `id: Long` | ❌ Tipo incompatible | Convertir a String |
| `usuarioId: String` | `usuarioId: Long` | ❌ Tipo incompatible | Convertir a String |
| `libroId: String` | `libroId: Long` / `ejemplarId: Long` | ❌ Tipo y nombre | Unificar a `libroId: String` |
| `fechaPrestamo: String` (ISO-8601) | `fechaPrestamo: LocalDate` | ❌ Formato | Serializar como ISO-8601 |
| `fechaDevolucion: String` | `fechaDevolucion: LocalDate` | ❌ Formato | Serializar como ISO-8601 |
| `estado: String` (minúscula) | `estado: Enum` | ⚠️ Formato | Serializar como String minúscula |
| Validación stock | No implementada | ❌ Falta lógica | Implementar decremento/incremento |
| Validación duplicados | Parcial | ⚠️ Incompleta | Mejorar validación |
| Idempotencia | No implementada | ❌ Falta funcionalidad | Agregar `Idempotency-Key` header |

#### Notificaciones
| Campo Android Esperado | Estado Actual | Gap | Resolución Propuesta |
|------------------------|--------------|-----|---------------------|
| `id: String` (UUID) | `id: Long` | ❌ Tipo incompatible | Convertir a String |
| `usuarioId: String` | `usuarioId: Long` | ❌ Tipo incompatible | Convertir a String |
| `fechaCreacion: String` (ISO-8601) | `fechaCreacion: LocalDateTime` | ❌ Formato | Serializar como ISO-8601 UTC |
| `tipo: String` (minúscula) | `tipo: Enum` | ⚠️ Formato | Serializar como String minúscula |
| Paginación | Sin paginación | ❌ Falta funcionalidad | Implementar paginación |

### 3.2 Gaps Transversales

| Aspecto | Estado Actual | Gap | Resolución |
|---------|--------------|-----|-----------|
| **Errores** | Formato inconsistente entre servicios | ⚠️ Parcial | Estandarizar `ErrorResponseDTO` canónico |
| **Paginación** | No implementada en ningún servicio | ❌ Crítico | Implementar `PageResponseDTO<T>` |
| **Versionado** | Mezcla de `/api/` y `/api/v1/` | ⚠️ Inconsistente | Unificar a `/api/v1/` |
| **Fechas** | `LocalDate`/`LocalDateTime` en JSON | ❌ Formato incorrecto | ISO-8601 UTC en todas las respuestas |
| **ETags/304** | No implementado | ❌ Falta funcionalidad | Agregar soporte para cache offline |
| **X-Request-Id** | No implementado | ❌ Falta trazabilidad | Agregar correlación de requests |
| **Health/Readiness** | No configurado | ❌ Falta observabilidad | Configurar Actuator endpoints |

### 3.3 Priorización de Gaps

**Críticos (Bloquean compatibilidad)**:
1. Conversión de IDs `Long` → `String` (UUID)
2. Formato de fechas ISO-8601
3. Paginación en listados
4. Validación de stock en préstamos

**Importantes (Afectan UX)**:
5. Filtros query string en Libros
6. Idempotencia en operaciones sensibles
7. Estandarización de errores
8. Unificación de versionado

**Deseables (Mejoran calidad)**:
9. ETags para cache offline
10. X-Request-Id para trazabilidad
11. Health/Readiness endpoints
12. Métricas y observabilidad

## 4. Matriz de Compatibilidad Completa: Endpoints y Contratos

### 4.1 Servicio: Usuarios

| Endpoint | Método | Request | Response | Estado Actual | Cambios Requeridos |
|----------|--------|---------|----------|---------------|-------------------|
| `/api/v1/auth/login` | POST | `LoginRequest` | `AuthResponse` | ✅ Existe | Ninguno |
| `/api/v1/usuarios` | GET | Query: `?page=0&pageSize=20` | `PageResponseDTO<UsuarioDTO>` | ⚠️ Sin paginación | Agregar paginación |
| `/api/v1/usuarios` | POST | `UsuarioCreateRequest` | `UsuarioDTO` | ✅ Existe | Convertir `id` a String |
| `/api/v1/usuarios/{id}` | GET | Path: `id: String` | `UsuarioDTO` | ✅ Existe | Convertir `id` a String |
| `/api/v1/usuarios/{id}` | PUT | `UsuarioCreateRequest` | `UsuarioDTO` | ✅ Existe | Convertir `id` a String |
| `/api/v1/usuarios/{id}` | DELETE | Path: `id: String` | `204 No Content` | ✅ Existe | Convertir `id` a String |
| `/api/v1/usuarios/me` | GET | Header: `Authorization` | `UsuarioDTO` | ❌ No implementado | Implementar endpoint |
| `/api/v1/usuarios/email/{email}` | GET | Path: `email: String` | `UsuarioDTO` | ✅ Existe | Mantener |
| `/api/v1/usuarios/rut/{rut}` | GET | Path: `rut: String` | `UsuarioDTO` | ✅ Existe | Mantener |

**Request DTOs**:
- `LoginRequest`: `email: String`, `password: String` ✅
- `UsuarioCreateRequest`: `rut`, `nombre`, `apellido`, `email`, `password`, `telefono`, `direccion` ✅

**Response DTOs**:
- `UsuarioDTO`: 
  - `id: String` (UUID) ❌ → Cambiar de `Long`
  - `nombre: String` ✅
  - `email: String` ✅
  - `rol: String` ⚠️ → Cambiar de `List<String>` a String principal
  - `activo: Boolean` ✅
  - `fechaCreacion: String` (ISO-8601) ❌ → Cambiar de `LocalDateTime`

### 4.2 Servicio: Libros

| Endpoint | Método | Request | Response | Estado Actual | Cambios Requeridos |
|----------|--------|---------|----------|---------------|-------------------|
| `/api/v1/libros` | GET | Query: `?page=0&pageSize=20&q=texto&categoria=nombre&autor=nombre&disponibles=true` | `PageResponseDTO<LibroDTO>` | ⚠️ Sin paginación/filtros | Agregar paginación y filtros |
| `/api/v1/libros` | POST | `LibroCreateRequest` | `LibroDTO` | ✅ Existe | Convertir `id` a String |
| `/api/v1/libros/{id}` | GET | Path: `id: String` | `LibroDTO` | ✅ Existe | Convertir `id` a String |
| `/api/v1/libros/{id}` | PUT | `LibroCreateRequest` | `LibroDTO` | ✅ Existe | Convertir `id` a String |
| `/api/v1/libros/{id}` | DELETE | Path: `id: String` | `MensajeResponse` | ✅ Existe | Convertir `id` a String |
| `/api/v1/libros/buscar` | POST | `BusquedaRequest` | `List<LibroDTO>` | ✅ Existe | Agregar paginación o convertir a GET |
| `/api/v1/libros/disponibles` | GET | Query: `?page=0&pageSize=20` | `PageResponseDTO<LibroDTO>` | ⚠️ Sin paginación | Agregar paginación |
| `/api/v1/libros/categoria/{categoria}` | GET | Query: `?page=0&pageSize=20` | `PageResponseDTO<LibroDTO>` | ⚠️ Sin paginación | Agregar paginación |
| `/api/v1/libros/autor/{autor}` | GET | Query: `?page=0&pageSize=20` | `PageResponseDTO<LibroDTO>` | ⚠️ Sin paginación | Agregar paginación |
| `/api/v1/libros/{id}/stock` | PATCH | Query: `?cantidad=15` | `LibroDTO` | ✅ Existe | Convertir `id` a String |
| `/api/v1/libros/verificar-isbn/{isbn}` | GET | Path: `isbn: String` | `MensajeResponse` | ✅ Existe | Mantener |

**Request DTOs**:
- `LibroCreateRequest`: 
  - `titulo: String` ✅
  - `isbn: String` ✅ → Agregar validación 10/13 dígitos
  - `autorId: Long` ⚠️ → Cambiar a `String` (UUID) o mantener y convertir internamente
  - `categoriaId: Long` ⚠️ → Cambiar a `String` (UUID) o mantener y convertir internamente
  - `cantidadTotal: Integer` ⚠️ → Renombrar a `stock`
- `BusquedaRequest`: Convertir a query params o mantener POST con paginación

**Response DTOs**:
- `LibroDTO`:
  - `id: String` (UUID) ❌ → Cambiar de `Long`
  - `titulo: String` ✅
  - `autor: String` ⚠️ → Cambiar de `AutorDTO` a String (nombre completo)
  - `categoria: String` ⚠️ → Cambiar de `CategoriaDTO` a String (nombre)
  - `isbn: String` ✅
  - `anio: Integer` ⚠️ → Renombrar de `anioPublicacion`
  - `stock: Integer` ⚠️ → Renombrar de `cantidadTotal`
  - `disponibles: Integer` ⚠️ → Renombrar de `cantidadDisponible`
  - `portadaUrl: String?` ✅ (opcional)
  - `descripcion: String?` ✅ (opcional)
  - `fechaCreacion: String` (ISO-8601) ❌ → Cambiar de `LocalDateTime`

### 4.3 Servicio: Préstamos

| Endpoint | Método | Request | Response | Estado Actual | Cambios Requeridos |
|----------|--------|---------|----------|---------------|-------------------|
| `/api/v1/prestamos` | POST | `PrestamoCreateRequest` + Header: `Idempotency-Key` | `PrestamoDTO` | ✅ Existe | Agregar idempotencia, validar stock |
| `/api/v1/prestamos/{id}` | GET | Path: `id: String` | `PrestamoDTO` | ✅ Existe | Convertir `id` a String |
| `/api/v1/prestamos/usuario/{usuarioId}` | GET | Query: `?page=0&pageSize=20` | `PageResponseDTO<PrestamoDTO>` | ⚠️ Sin paginación | Agregar paginación |
| `/api/v1/prestamos/estado/{estado}` | GET | Query: `?page=0&pageSize=20` | `PageResponseDTO<PrestamoDTO>` | ⚠️ Sin paginación | Agregar paginación |
| `/api/v1/prestamos/{id}/renovar` | POST | Path: `id: String` | `PrestamoDTO` | ✅ Existe | Convertir `id`, validar reglas |
| `/api/v1/prestamos/{id}/devolver` | POST | Path: `id: String` | `PrestamoDTO` | ✅ Existe | Convertir `id`, incrementar disponibles |

**Request DTOs**:
- `PrestamoCreateRequest`:
  - `usuarioId: String` (UUID) ❌ → Cambiar de `Long`
  - `libroId: String` (UUID) ❌ → Cambiar de `Long`
  - `fechaPrestamo: String?` (ISO-8601) ⚠️ → Opcional, default hoy
  - `fechaDevolucion: String?` (ISO-8601) ⚠️ → Opcional, calcular automáticamente

**Response DTOs**:
- `PrestamoDTO`:
  - `id: String` (UUID) ❌ → Cambiar de `Long`
  - `usuarioId: String` (UUID) ❌ → Cambiar de `Long`
  - `libroId: String` (UUID) ❌ → Cambiar de `Long` (unificar con `ejemplarId`)
  - `fechaPrestamo: String` (ISO-8601) ❌ → Cambiar de `LocalDate`
  - `fechaDevolucion: String` (ISO-8601) ❌ → Cambiar de `LocalDate`
  - `fechaVencimiento: String?` (ISO-8601) ❌ → Cambiar de `LocalDate` si existe
  - `estado: String` (minúscula) ⚠️ → Cambiar de Enum a String
  - `renovaciones: Integer` ✅
  - `observaciones: String?` ✅ (opcional)

### 4.4 Servicio: Notificaciones

| Endpoint | Método | Request | Response | Estado Actual | Cambios Requeridos |
|----------|--------|---------|----------|---------------|-------------------|
| `/api/v1/notificaciones` | POST | `NotificacionRequest` | `NotificacionDTO` | ✅ Existe | Convertir `id` a String |
| `/api/v1/notificaciones/{id}` | GET | Path: `id: String` | `NotificacionDTO` | ✅ Existe | Convertir `id` a String |
| `/api/v1/notificaciones/usuario/{usuarioId}` | GET | Query: `?page=0&pageSize=20&estado=pendiente&tipo=in_app` | `PageResponseDTO<NotificacionDTO>` | ⚠️ Sin paginación/filtros | Agregar paginación y filtros |
| `/api/v1/notificaciones/pendientes` | GET | Query: `?page=0&pageSize=20` | `PageResponseDTO<NotificacionDTO>` | ⚠️ Sin paginación | Agregar paginación |
| `/api/v1/notificaciones/{id}/enviar` | PATCH | Path: `id: String` | `NotificacionDTO` | ✅ Existe | Convertir `id` a String |
| `/api/v1/notificaciones/{id}/leer` | PATCH | Path: `id: String` | `NotificacionDTO` | ✅ Existe | Convertir `id` a String |
| `/api/v1/notificaciones/{id}` | DELETE | Path: `id: String` | `MensajeResponse` | ✅ Existe | Convertir `id` a String |

**Request DTOs**:
- `NotificacionRequest`:
  - `usuarioId: String` (UUID) ❌ → Cambiar de `Long`
  - `titulo: String` ✅
  - `mensaje: String` ✅
  - `tipo: String` (minúscula) ⚠️ → Cambiar de Enum a String
  - `destinatarioEmail: String?` ✅ (opcional)

**Response DTOs**:
- `NotificacionDTO`:
  - `id: String` (UUID) ❌ → Cambiar de `Long`
  - `usuarioId: String` (UUID) ❌ → Cambiar de `Long`
  - `titulo: String` ✅
  - `mensaje: String` ✅
  - `tipo: String` (minúscula) ⚠️ → Cambiar de Enum a String
  - `estado: String` (minúscula) ⚠️ → Cambiar de Enum a String
  - `fechaCreacion: String` (ISO-8601 UTC) ❌ → Cambiar de `LocalDateTime`
  - `fechaEnvio: String?` (ISO-8601 UTC) ❌ → Cambiar de `LocalDateTime`
  - `fechaLectura: String?` (ISO-8601 UTC) ❌ → Cambiar de `LocalDateTime`

### 4.5 Servicio: Informes

| Endpoint | Método | Request | Response | Estado Actual | Cambios Requeridos |
|----------|--------|---------|----------|---------------|-------------------|
| `/api/v1/informes` | GET | Query: `?page=0&pageSize=20` | `PageResponseDTO<InformeDTO>` | ⚠️ Sin paginación | Agregar paginación |
| `/api/v1/informes` | POST | `InformeCreateRequest` | `InformeDTO` | ✅ Existe | Convertir IDs a String |
| `/api/v1/informes/{id}` | GET | Path: `id: String` | `InformeDTO` | ✅ Existe | Convertir `id` a String |

**Request DTOs**:
- `InformeCreateRequest`:
  - `titulo: String` ✅
  - `descripcion: String?` ✅ (opcional)
  - `usuarioId: String` (UUID) ❌ → Cambiar de `Long`
  - `prestamoId: String` (UUID) ❌ → Cambiar de `Long`

**Response DTOs**:
- `InformeDTO`:
  - `id: String` (UUID) ❌ → Cambiar de `Long`
  - `titulo: String` ✅
  - `descripcion: String?` ✅ (opcional)
  - `usuarioId: String` (UUID) ❌ → Cambiar de `Long`
  - `prestamoId: String` (UUID) ❌ → Cambiar de `Long`
  - `fechaCreacion: String` (ISO-8601 UTC) ❌ → Cambiar de `LocalDateTime`

## 5. Matriz de Compatibilidad: Entidades Mínimas

### 5.1 Usuario
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "nombre": "Juan",
  "email": "juan@example.com",
  "rol": "usuario",
  "activo": true
}
```
**Campos obligatorios**: `id`, `nombre`, `email`, `rol`, `activo`
**Campos opcionales**: `apellido`, `telefono`, `rut`, `direccion`

### 5.2 Libro
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "titulo": "Cien Años de Soledad",
  "autor": "Gabriel García Márquez",
  "categoria": "Ficción",
  "isbn": "978-8437604947",
  "anio": 1967,
  "editorial": "Sudamericana",
  "stock": 10,
  "disponibles": 8,
  "portadaUrl": "https://images.example.com/portada.jpg",
  "descripcion": "Una obra maestra..."
}
```
**Campos obligatorios**: `id`, `titulo`, `autor`, `categoria`, `isbn`, `anio`, `editorial`, `stock`, `disponibles`
**Campos opcionales**: `portadaUrl`, `descripcion`, `idioma`, `paginas`

### 5.3 Préstamo
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "usuarioId": "660e8400-e29b-41d4-a716-446655440001",
  "libroId": "770e8400-e29b-41d4-a716-446655440002",
  "fechaPrestamo": "2024-03-01",
  "fechaDevolucion": "2024-03-15",
  "estado": "activo",
  "observaciones": "Préstamo regular"
}
```
**Campos obligatorios**: `id`, `usuarioId`, `libroId`, `fechaPrestamo`, `fechaDevolucion`, `estado`
**Campos opcionales**: `observaciones`, `renovaciones`

### 5.4 Notificación
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "usuarioId": "660e8400-e29b-41d4-a716-446655440001",
  "titulo": "Préstamo próximo a vencer",
  "mensaje": "Tu préstamo vence el 15 de marzo",
  "tipo": "in_app",
  "estado": "pendiente",
  "fechaCreacion": "2024-03-10T10:00:00Z"
}
```

## 6. Reglas de Negocio Transversales

### 6.1 Stock/Disponibles
- **Crear préstamo**: `disponibles > 0` → decrementa en 1
- **Devolución**: incrementa en 1; no superar `stock`
- **Validación**: `stock >= disponibles` siempre
- **Código error**: `CONFLICT` si `disponibles == 0`

### 6.2 Estados de Préstamo
- **Transiciones válidas**:
  - `pendiente` → `activo` (confirmar)
  - `pendiente` → `cancelado`
  - `activo` → `devuelto`
  - `activo` → `vencido` (automático si `hoy > fechaDevolucion`)
  - `vencido` → `devuelto` (con marca de mora)
  - `devuelto` → terminal
- **Validación duplicidad**: No permitir préstamo `activo` del mismo `libroId` para mismo `usuarioId`
- **Código error**: `CONFLICT` si duplicado, `DOMAIN_RULE_VIOLATION` si transición inválida

### 6.3 Validación ISBN
- **Formato**: 10 o 13 dígitos
- **Normalización**: Permitir guiones, normalizar internamente
- **Código error**: `VALIDATION_ERROR` si formato inválido

## 7. Seguridad y Acceso

### 7.1 Autenticación
- **Método**: Bearer Token (JWT)
- **Header**: `Authorization: Bearer <token>`
- **Mock en dev**: Permitir token de prueba para desarrollo

### 7.2 Autorización por Rol
- **admin/bibliotecario**: CRUD Libros, Gestión Préstamos, Reportes, Ver todos usuarios
- **usuario**: Ver catálogo, sus propios préstamos, su perfil
- **Código error**: `FORBIDDEN` si sin permisos

### 7.3 Rate Limiting
- **Escritura**: 10 requests/minuto por usuario
- **Lectura**: 100 requests/minuto por usuario
- **Código error**: `429 TOO_MANY_REQUESTS` con header `Retry-After`

## 7. Propuesta de Modificaciones por Servicio

### 7.1 Servicio: Usuarios (`Gestión de Usuarios`)

#### Cambios en DTOs
1. **UsuarioDTO**:
   - Cambiar `id: Long` → `id: String` (UUID)
   - Asegurar `rol` como String simple (no List)
   - Agregar campo `rol` principal si no existe
   - Normalizar `fechaCreacion` a ISO-8601 UTC

2. **UsuarioCreateRequest**:
   - Mantener validaciones actuales
   - Agregar validación de formato email

#### Cambios en Controller
1. **Endpoints a ajustar**:
   - `GET /api/v1/usuarios` → Agregar paginación
   - `GET /api/v1/usuarios/{id}` → Retornar UUID como String
   - `GET /api/v1/usuarios/me` → Implementar correctamente

2. **Paginación**:
   - Agregar `Pageable` a listados
   - Retornar `PageResponseDTO` con estructura canónica

#### Cambios en Error Handling
1. **GlobalExceptionHandler**:
   - Asegurar formato canónico de `ErrorResponseDTO`
   - Mapear excepciones a códigos estándar

#### Campos a Deprecar (v2)
- Ninguno inicialmente

### 7.2 Servicio: Libros (`LibrosCatalogo`)

#### Cambios en DTOs
1. **LibroDTO**:
   - Cambiar `id: Long` → `id: String` (UUID)
   - Cambiar `anio: Integer` → `anio: Integer` (mantener)
   - Asegurar `autor` como String simple (nombre completo)
   - Asegurar `categoria` como String simple (nombre)
   - Normalizar `fechaCreacion` a ISO-8601 UTC
   - Renombrar `cantidadTotal` → `stock` (si aplica)
   - Renombrar `cantidadDisponible` → `disponibles` (si aplica)

2. **LibroCreateRequest**:
   - Validar ISBN (10 o 13 dígitos)
   - Normalizar ISBN (quitar guiones)

#### Cambios en Controller
1. **Endpoints a ajustar**:
   - `GET /api/v1/libros` → Agregar paginación y filtros query
   - `GET /api/v1/libros/{id}` → Retornar UUID como String
   - `POST /api/v1/libros/buscar` → Convertir a query params o mantener POST con paginación

2. **Filtros query**:
   - `?q=<texto>` → búsqueda general
   - `?categoria=<nombre>` → filtrar por categoría
   - `?autor=<nombre>` → filtrar por autor
   - `?disponibles=true` → solo disponibles
   - `?page=0&pageSize=20` → paginación

#### Cambios en Modelo
1. **Libro entity**:
   - Mantener `Long id` en persistencia
   - Agregar método `toUUIDString()` para conversión

#### Campos a Deprecar (v2)
- `idioma`, `paginas` (si no se usan en Android)

### 7.3 Servicio: Préstamos (`Gestión de prestamos`)

#### Cambios en DTOs
1. **PrestamoDTO**:
   - Cambiar `id: Long` → `id: String` (UUID)
   - Cambiar `usuarioId: Long` → `usuarioId: String` (UUID)
   - Cambiar `libroId: Long` → `libroId: String` (UUID)
   - Cambiar `fechaPrestamo: LocalDate` → `String` (ISO-8601)
   - Cambiar `fechaDevolucion: LocalDate` → `String` (ISO-8601)
   - Cambiar `fechaVencimiento: LocalDate` → `String` (ISO-8601) si existe
   - Asegurar `estado` como String en minúscula
   - Normalizar `createdAt`, `updatedAt` a ISO-8601 UTC si se exponen

2. **PrestamoCreateRequest**:
   - Validar que `usuarioId` y `libroId` existan
   - Validar que libro tenga `disponibles > 0`
   - Validar que no exista préstamo activo duplicado

#### Cambios en Controller
1. **Endpoints a ajustar**:
   - `POST /api/v1/prestamos` → Agregar `Idempotency-Key` header
   - `GET /api/v1/prestamos/usuario/{usuarioId}` → Agregar paginación
   - `GET /api/v1/prestamos/estado/{estado}` → Agregar paginación
   - `POST /api/v1/prestamos/{id}/renovar` → Validar reglas de renovación
   - `POST /api/v1/prestamos/{id}/devolver` → Incrementar disponibles

2. **Validaciones**:
   - Verificar stock antes de crear
   - Verificar duplicados antes de crear
   - Validar transiciones de estado

#### Cambios en Service
1. **PrestamoService**:
   - Implementar lógica de stock (decrementar/incrementar)
   - Implementar validación de duplicados
   - Implementar cálculo automático de `vencido`
   - Comunicación con servicio Libros para validar stock

#### Campos a Deprecar (v2)
- `ejemplarId` (usar `libroId`)

### 7.4 Servicio: Notificaciones (`Notificaciones`)

#### Cambios en DTOs
1. **NotificacionDTO**:
   - Cambiar `id: Long` → `id: String` (UUID)
   - Cambiar `usuarioId: Long` → `usuarioId: String` (UUID)
   - Normalizar `fechaCreacion`, `fechaEnvio`, `fechaLectura` a ISO-8601 UTC
   - Asegurar `tipo` y `estado` como String en minúscula

#### Cambios en Controller
1. **Endpoints a ajustar**:
   - `GET /api/v1/notificaciones/usuario/{usuarioId}` → Agregar paginación
   - `GET /api/v1/notificaciones/pendientes` → Agregar paginación
   - Agregar filtro `?estado=<estado>` y `?tipo=<tipo>`

#### Campos a Deprecar (v2)
- Ninguno inicialmente

### 7.5 Servicio: Informes (`gestion-de-informes`)

#### Cambios en DTOs
1. **InformeDTO**:
   - Cambiar `id: Long` → `id: String` (UUID)
   - Cambiar `usuarioId: Long` → `usuarioId: String` (UUID)
   - Cambiar `prestamoId: Long` → `prestamoId: String` (UUID)
   - Normalizar `fechaCreacion` a ISO-8601 UTC

#### Cambios en Controller
1. **Endpoints a ajustar**:
   - `GET /api/v1/informes` → Agregar paginación
   - Asegurar versionado `/api/v1/informes` (no `/api/informes`)

## 8. Plan de Implementación Iterativo

### Fase 1: Fundación (Semana 1)
1. **Crear DTOs base compartidos**:
   - `ErrorResponseDTO` canónico (ya existe, verificar formato)
   - `PageResponseDTO` para paginación
   - Utilidades de conversión `Long` ↔ `String` (UUID)

2. **Ajustar ErrorResponseDTO en todos los servicios**:
   - Verificar que todos usen el mismo formato
   - Asegurar códigos estándar

3. **Implementar paginación base**:
   - Crear `PageResponseDTO<T>`
   - Aplicar a al menos un endpoint por servicio

### Fase 2: Conversión de IDs (Semana 2)
1. **Servicio Usuarios**:
   - Modificar `UsuarioDTO` para usar `String id`
   - Agregar conversión en mappers
   - Actualizar controllers

2. **Servicio Libros**:
   - Modificar `LibroDTO` para usar `String id`
   - Actualizar controllers

3. **Servicio Préstamos**:
   - Modificar `PrestamoDTO` para usar `String id`, `usuarioId`, `libroId`
   - Actualizar validaciones

### Fase 3: Normalización de Fechas (Semana 3)
1. **Configurar serialización ISO-8601**:
   - Ajustar `Jackson` para fechas
   - Asegurar UTC en todas las respuestas

2. **Actualizar DTOs**:
   - Cambiar `LocalDate`/`LocalDateTime` a `String` en DTOs
   - Mantener tipos originales en entidades

### Fase 4: Reglas de Negocio (Semana 4)
1. **Stock/Disponibles**:
   - Implementar lógica en Préstamos
   - Comunicación con servicio Libros
   - Validaciones y errores `CONFLICT`

2. **Estados de Préstamo**:
   - Implementar máquina de estados
   - Validar transiciones
   - Cálculo automático de `vencido`

### Fase 5: Paginación y Filtros (Semana 5)
1. **Aplicar paginación a todos los listados**
2. **Implementar filtros query en Libros y Préstamos**
3. **Documentar combinaciones válidas**

### Fase 6: Idempotencia y Seguridad (Semana 6)
1. **Implementar `Idempotency-Key` en endpoints sensibles**
2. **Ajustar autorización por roles**
3. **Configurar rate limiting básico**

### Fase 7: OpenAPI y Documentación (Semana 7)
1. **Actualizar OpenAPI specs**:
   - Agregar ejemplos de request/response
   - Documentar nullability
   - Documentar códigos de error

2. **Validar contratos**:
   - Generar clientes Kotlin desde OpenAPI
   - Comparar con data classes de Android

### Fase 8: Semillas y Testing (Semana 8)
1. **Preparar datos semilla coherentes**:
   - 10-15 libros
   - 5-10 usuarios (admin, bibliotecario, usuario)
   - Algunos préstamos en diferentes estados

2. **Tests de contrato**:
   - Validar serialización con modelos Kotlin
   - Verificar tipos, nullability, enums

## 8. Plan de Semillas por Entorno y Dataset Ejemplo

### 8.1 Estrategia por Entorno

#### Desarrollo (dev)
- **Carga automática**: Sí, al iniciar aplicación
- **Cantidad**: Completa (10-15 libros, 5-10 usuarios, 10-15 préstamos)
- **Propósito**: Desarrollo y pruebas manuales
- **Reset**: Permitir resetear datos fácilmente
- **Logs**: Verbosos para debugging

#### Testing (test)
- **Carga automática**: Sí, datos controlados
- **Cantidad**: Mínima necesaria para tests (5 libros, 3 usuarios, 5 préstamos)
- **Propósito**: Tests automatizados
- **Reset**: Limpiar antes de cada suite de tests
- **Logs**: Normales

#### Producción (prod)
- **Carga automática**: No
- **Cantidad**: Solo migraciones controladas
- **Propósito**: Datos reales de usuarios
- **Reset**: No permitido
- **Logs**: Solo errores y warnings

### 8.2 Dataset Ejemplo Completo

#### Usuarios (5 usuarios)

1. **Admin**:
   - Email: `admin@biblioteca.local`
   - Password: `admin123`
   - Rol: `admin`
   - Nombre: "Administrador"
   - Activo: `true`

2. **Bibliotecario**:
   - Email: `bibliotecario@biblioteca.local`
   - Password: `biblio123`
   - Rol: `bibliotecario`
   - Nombre: "María González"
   - Activo: `true`

3. **Usuario 1**:
   - Email: `juan.perez@example.com`
   - Password: `usuario123`
   - Rol: `usuario`
   - Nombre: "Juan Pérez"
   - Activo: `true`

4. **Usuario 2**:
   - Email: `ana.garcia@example.com`
   - Password: `usuario123`
   - Rol: `usuario`
   - Nombre: "Ana García"
   - Activo: `true`

5. **Usuario 3 (Inactivo)**:
   - Email: `carlos.lopez@example.com`
   - Password: `usuario123`
   - Rol: `usuario`
   - Nombre: "Carlos López"
   - Activo: `false`

#### Libros (12 libros)

1. **Cien Años de Soledad**
   - ISBN: `978-8437604947`
   - Autor: "Gabriel García Márquez"
   - Categoría: "Ficción"
   - Año: 1967
   - Editorial: "Sudamericana"
   - Stock: 10
   - Disponibles: 8
   - Portada: `https://images.example.com/cien-anios.jpg`

2. **La Casa de los Espíritus**
   - ISBN: `978-8401337208`
   - Autor: "Isabel Allende"
   - Categoría: "Ficción"
   - Año: 1982
   - Stock: 8
   - Disponibles: 6

3. **Rebelión en la Granja**
   - ISBN: `978-8499890944`
   - Autor: "George Orwell"
   - Categoría: "Ciencia Ficción"
   - Año: 1945
   - Stock: 15
   - Disponibles: 12

4. **Asesinato en el Orient Express**
   - ISBN: `978-8490325782`
   - Autor: "Agatha Christie"
   - Categoría: "Misterio"
   - Año: 1934
   - Stock: 12
   - Disponibles: 10

5. **Orgullo y Prejuicio**
   - ISBN: `978-8491059258`
   - Autor: "Jane Austen"
   - Categoría: "Romance"
   - Año: 1813
   - Stock: 20
   - Disponibles: 18

6. **Rayuela**
   - ISBN: `978-8437604948`
   - Autor: "Julio Cortázar"
   - Categoría: "Ficción"
   - Año: 1963
   - Stock: 7
   - Disponibles: 5

7. **1984**
   - ISBN: `978-8499890945`
   - Autor: "George Orwell"
   - Categoría: "Ciencia Ficción"
   - Año: 1949
   - Stock: 18
   - Disponibles: 15

8. **El Aleph**
   - ISBN: `978-8437604949`
   - Autor: "Jorge Luis Borges"
   - Categoría: "Ficción"
   - Año: 1949
   - Stock: 9
   - Disponibles: 7

9. **Crimen y Castigo**
   - ISBN: `978-8491059259`
   - Autor: "Fiódor Dostoyevski"
   - Categoría: "Ficción"
   - Año: 1866
   - Stock: 11
   - Disponibles: 9

10. **El Quijote**
    - ISBN: `978-8437604950`
    - Autor: "Miguel de Cervantes"
    - Categoría: "Ficción"
    - Año: 1605
    - Stock: 25
    - Disponibles: 22

11. **Sapiens**
    - ISBN: `978-8499926223`
    - Autor: "Yuval Noah Harari"
    - Categoría: "Historia"
    - Año: 2011
    - Stock: 14
    - Disponibles: 12

12. **El Código Da Vinci**
    - ISBN: `978-8408096785`
    - Autor: "Dan Brown"
    - Categoría: "Misterio"
    - Año: 2003
    - Stock: 16
    - Disponibles: 13

#### Préstamos (8 préstamos en diferentes estados)

1. **Préstamo Activo** (Usuario: juan.perez, Libro: Cien Años de Soledad)
   - Estado: `activo`
   - Fecha Préstamo: `2024-03-01`
   - Fecha Devolución: `2024-03-15`
   - Renovaciones: 0

2. **Préstamo Activo** (Usuario: ana.garcia, Libro: La Casa de los Espíritus)
   - Estado: `activo`
   - Fecha Préstamo: `2024-03-05`
   - Fecha Devolución: `2024-03-19`
   - Renovaciones: 1

3. **Préstamo Vencido** (Usuario: juan.perez, Libro: Rebelión en la Granja)
   - Estado: `vencido`
   - Fecha Préstamo: `2024-02-15`
   - Fecha Devolución: `2024-03-01` (venció)
   - Renovaciones: 0

4. **Préstamo Devuelto** (Usuario: ana.garcia, Libro: Orgullo y Prejuicio)
   - Estado: `devuelto`
   - Fecha Préstamo: `2024-02-10`
   - Fecha Devolución: `2024-02-24`
   - Fecha Real Devolución: `2024-02-23`
   - Renovaciones: 0

5. **Préstamo Pendiente** (Usuario: juan.perez, Libro: Asesinato en el Orient Express)
   - Estado: `pendiente`
   - Fecha Préstamo: `2024-03-10`
   - Fecha Devolución: `2024-03-24`
   - Renovaciones: 0

6. **Préstamo Devuelto con Mora** (Usuario: ana.garcia, Libro: 1984)
   - Estado: `devuelto`
   - Fecha Préstamo: `2024-02-01`
   - Fecha Devolución: `2024-02-15` (venció)
   - Fecha Real Devolución: `2024-02-18` (3 días de mora)
   - Renovaciones: 0

7. **Préstamo Activo** (Usuario: juan.perez, Libro: Rayuela)
   - Estado: `activo`
   - Fecha Préstamo: `2024-03-08`
   - Fecha Devolución: `2024-03-22`
   - Renovaciones: 0

8. **Préstamo Cancelado** (Usuario: ana.garcia, Libro: El Aleph)
   - Estado: `cancelado`
   - Fecha Préstamo: `2024-03-12`
   - Fecha Devolución: `2024-03-26`
   - Renovaciones: 0

### 8.3 Implementación de Semillas

#### Configuración por Perfil

**application-dev.properties**:
```properties
spring.jpa.hibernate.ddl-auto=update
data.seed.enabled=true
data.seed.reset-on-startup=false
logging.level.com.example=DEBUG
```

**application-test.properties**:
```properties
spring.jpa.hibernate.ddl-auto=create-drop
data.seed.enabled=true
data.seed.reset-on-startup=true
logging.level.com.example=INFO
```

**application-prod.properties**:
```properties
spring.jpa.hibernate.ddl-auto=validate
data.seed.enabled=false
logging.level.com.example=WARN
```

#### Componente DataLoader Mejorado

- Verificar si datos ya existen antes de cargar
- Cargar en orden: Categorías → Autores → Libros → Usuarios → Préstamos
- Manejar errores gracefully
- Logging detallado de lo cargado
- Opción de resetear datos (solo dev/test)

## 9. Plan de Versionado y Deprecaciones

### 9.1 Estrategia de Versionado

#### Versión Actual: v1 (Estable)
- **Estado**: En desarrollo/alinhación
- **Objetivo**: Compatibilidad 100% con Android
- **Breaking Changes**: Mínimos, solo correcciones críticas
- **Soporte**: Indefinido hasta v2

#### Versión Futura: v2 (Opcional)
- **Estado**: Planificada
- **Objetivo**: Mejoras mayores, optimizaciones
- **Breaking Changes**: Permitidos con migración planificada
- **Soporte**: Paralelo con v1 durante período de transición

### 9.2 Política de Deprecaciones

#### Campos Deprecados en v1 (Mantener compatibilidad)

**LibroDTO**:
- `cantidadTotal` → Deprecar, usar `stock`
- `cantidadDisponible` → Deprecar, usar `disponibles`
- `anioPublicacion` → Deprecar, usar `anio`
- **Estrategia**: Mantener ambos campos, marcar deprecados en OpenAPI, remover en v2

**PrestamoDTO**:
- `ejemplarId` → Deprecar, usar `libroId`
- **Estrategia**: Mantener ambos, mapear internamente, remover en v2

#### Proceso de Deprecación

1. **Fase 1 (v1)**: Marcar campo como `@Deprecated` en código y OpenAPI
2. **Fase 2 (v1)**: Mantener campo pero documentar que se removerá en v2
3. **Fase 3 (v2)**: Remover campo completamente
4. **Migración**: Proporcionar guía de migración Android antes de v2

#### Headers de Deprecación

Agregar header en respuestas con campos deprecados:
```
Deprecation: true
Sunset: 2025-12-31T23:59:59Z
Link: </api/v2/libros>; rel="successor-version"
```

### 9.3 Plan de Migración v1 → v2

#### Timeline Propuesto
- **Q1 2025**: Finalizar v1 estable
- **Q2 2025**: Diseño v2 con breaking changes
- **Q3 2025**: Desarrollo v2 en paralelo
- **Q4 2025**: Lanzamiento v2, soporte dual 6 meses
- **Q2 2026**: Deprecar v1, migración completa

#### Breaking Changes Planificados para v2
1. Remover campos deprecados
2. Cambiar estructura de algunos DTOs anidados
3. Nuevos endpoints optimizados
4. Cambios en filtros y paginación (si necesario)

## 10. Plan de Pruebas de Contrato y Criterios de Éxito

### 10.1 Estrategia de Pruebas de Contrato

#### Objetivo
Validar que los contratos API (OpenAPI) son 100% compatibles con los data classes Kotlin de la app Android, sin necesidad de modificar la app.

#### Enfoque: Consumer-Driven Contracts
1. **Exportar modelos Android**: Obtener data classes Kotlin actuales
2. **Generar OpenAPI desde código**: Crear spec desde modelos Java actuales
3. **Comparar y mapear**: Identificar diferencias campo a campo
4. **Ajustar backend**: Modificar DTOs para coincidir con Android
5. **Validar serialización**: Tests que validen JSON → Kotlin objects

### 10.2 Suite de Pruebas de Contrato

#### Test 1: Validación de Tipos
- **Objetivo**: Verificar que tipos JSON coinciden con tipos Kotlin
- **Ejemplo**: `id: String` en JSON debe mapear a `id: String` en Kotlin (no `Long`)
- **Herramienta**: Jackson ObjectMapper + Kotlin data classes

#### Test 2: Validación de Nombres
- **Objetivo**: Verificar que nombres de campos coinciden exactamente
- **Ejemplo**: `fechaDevolucion` en JSON debe mapear a `fechaDevolucion` en Kotlin
- **Herramienta**: Comparación de schemas OpenAPI vs Kotlin

#### Test 3: Validación de Nullability
- **Objetivo**: Verificar que campos opcionales/nullables coinciden
- **Ejemplo**: `portadaUrl: String?` en Kotlin debe ser `nullable: true` en OpenAPI
- **Herramienta**: Validación de schemas

#### Test 4: Validación de Enums
- **Objetivo**: Verificar que valores de enum coinciden
- **Ejemplo**: `estado: "activo"` en JSON debe ser válido en enum Kotlin
- **Herramienta**: Comparación de valores permitidos

#### Test 5: Validación de Fechas
- **Objetivo**: Verificar formato ISO-8601 y parsing correcto
- **Ejemplo**: `"2024-03-15"` debe parsearse correctamente a `LocalDate` en Kotlin
- **Herramienta**: Tests de serialización/deserialización

#### Test 6: Validación de Paginación
- **Objetivo**: Verificar estructura de `PageResponseDTO`
- **Ejemplo**: `PageResponseDTO<LibroDTO>` debe tener `page`, `pageSize`, `total`, `items`
- **Herramienta**: Tests de respuesta paginada

#### Test 7: Validación de Errores
- **Objetivo**: Verificar formato de `ErrorResponseDTO`
- **Ejemplo**: Error debe tener `timestamp`, `path`, `code`, `message`, `fieldErrors?`
- **Herramienta**: Tests de manejo de errores

### 10.3 Criterios de Éxito

#### Criterio 1: 0 Fallos de Tipo
- Todos los campos numéricos, strings, booleans coinciden
- IDs son `String` (UUID) en ambos lados
- Arrays y objetos anidados coinciden

#### Criterio 2: 0 Fallos de Nombre
- Todos los nombres de campos en camelCase coinciden exactamente
- No hay diferencias de nomenclatura (snake_case vs camelCase)

#### Criterio 3: 0 Fallos de Enum
- Todos los valores de enum coinciden (minúscula, strings)
- No hay valores faltantes o extra

#### Criterio 4: 0 Fallos de Fecha
- Todas las fechas en formato ISO-8601
- Parsing correcto en Kotlin sin excepciones
- Zona horaria UTC consistente

#### Criterio 5: 0 Fallos de Nullability
- Campos opcionales documentados correctamente
- Valores por defecto cuando aplica

#### Criterio 6: 100% Cobertura de Endpoints
- Todos los endpoints usados por Android tienen tests
- Request y Response validados

### 10.4 Herramientas y Automatización

#### Herramientas Propuestas
1. **OpenAPI Generator**: Generar clientes Kotlin desde OpenAPI
2. **Jackson**: Validar serialización JSON
3. **JUnit 5**: Framework de testing
4. **MockK**: Mocking en Kotlin (si necesario)
5. **WireMock**: Mock de servicios para tests aislados

#### Automatización
- **CI/CD**: Ejecutar tests de contrato en cada PR
- **Pre-commit**: Validar schemas OpenAPI
- **Nightly**: Suite completa de contratos

#### Reportes
- Generar reporte de diferencias (si las hay)
- Dashboard de compatibilidad
- Alertas si se rompe contrato

## 11. Checklist de Despliegue Completo

### 11.1 Pre-despliegue

#### Validaciones Técnicas
- [ ] Todos los servicios compilan sin errores
- [ ] Tests unitarios pasan (cobertura > 80%)
- [ ] Tests de integración pasan
- [ ] Tests de contrato pasan (0 fallos)
- [ ] Linter/Code quality checks pasan
- [ ] Dependencias actualizadas y sin vulnerabilidades conocidas

#### Validaciones de Contrato
- [ ] OpenAPI specs actualizados y validados
- [ ] Schemas OpenAPI coinciden con modelos Android
- [ ] Ejemplos de request/response en OpenAPI
- [ ] Documentación de nullability completa
- [ ] Códigos de error documentados

#### Validaciones de Datos
- [ ] Datos semilla preparados y validados
- [ ] Scripts de migración probados
- [ ] Backup de base de datos actual (si aplica)
- [ ] Validación de integridad referencial

#### Validaciones de Configuración
- [ ] Variables de entorno configuradas
- [ ] URLs de microservicios correctas
- [ ] Secrets y credenciales configurados
- [ ] Logging configurado por entorno
- [ ] Health/Readiness endpoints configurados

#### Validaciones de Documentación
- [ ] Documentación de endpoints completa
- [ ] Guía de migración actualizada (si aplica)
- [ ] Changelog actualizado
- [ ] README actualizado

### 11.2 Orden de Despliegue

#### Fase 1: Servicios Base (Sin dependencias)
1. **Usuarios** (Puerto 8081)
   - Verificar: `GET /api/v1/usuarios` responde
   - Verificar: Health check OK
   - Verificar: Datos semilla cargados (dev/test)

#### Fase 2: Servicios de Catálogo
2. **Libros** (Puerto 8082)
   - Verificar: `GET /api/v1/libros` responde
   - Verificar: Health check OK
   - Verificar: Datos semilla cargados (dev/test)
   - Verificar: Comunicación con Usuarios (si aplica)

#### Fase 3: Servicios de Negocio
3. **Préstamos** (Puerto 8083)
   - **Depende de**: Usuarios, Libros
   - Verificar: `GET /api/v1/prestamos` responde
   - Verificar: Health check OK
   - Verificar: Comunicación con Usuarios y Libros OK
   - Verificar: Datos semilla cargados (dev/test)
   - **Validación crítica**: Crear préstamo funciona end-to-end

4. **Notificaciones** (Puerto 8084)
   - **Depende de**: Usuarios
   - Verificar: `GET /api/v1/notificaciones` responde
   - Verificar: Health check OK
   - Verificar: Comunicación con Usuarios OK

#### Fase 4: Servicios de Reportes
5. **Informes** (Puerto 8085)
   - **Depende de**: Usuarios, Préstamos
   - Verificar: `GET /api/v1/informes` responde
   - Verificar: Health check OK
   - Verificar: Comunicación con dependencias OK

### 11.3 Validaciones Post-Deploy

#### Health Checks (Inmediato)
- [ ] `GET /actuator/health` → `{"status":"UP"}`
- [ ] `GET /actuator/health/readiness` → `{"status":"UP"}`
- [ ] `GET /actuator/health/liveness` → `{"status":"UP"}`
- [ ] Verificar componentes individuales (DB, servicios externos)

#### Endpoints Básicos (Inmediato)
- [ ] `GET /api/v1/usuarios` → Respuesta 200 con paginación
- [ ] `GET /api/v1/libros` → Respuesta 200 con paginación
- [ ] `GET /api/v1/prestamos` → Respuesta 200 (o 401 si requiere auth)
- [ ] Swagger UI accesible: `http://localhost:{port}/swagger-ui.html`

#### Validaciones Funcionales (5 minutos post-deploy)
- [ ] Crear usuario → Respuesta 200 con `id: String`
- [ ] Buscar libro → Respuesta 200 con `id: String`, fechas ISO-8601
- [ ] Crear préstamo → Respuesta 201, stock decrementado
- [ ] Devolver préstamo → Respuesta 200, stock incrementado
- [ ] Paginación funciona: `?page=0&pageSize=20`
- [ ] Filtros funcionan: `?q=texto&categoria=nombre`

#### Validaciones de Contrato (10 minutos post-deploy)
- [ ] IDs son `String` (UUID) en todas las respuestas
- [ ] Fechas en formato ISO-8601 UTC
- [ ] Errores tienen formato canónico
- [ ] Enums son strings en minúscula
- [ ] Campos opcionales documentados correctamente

#### Validaciones de Comunicación (15 minutos post-deploy)
- [ ] Préstamos puede comunicarse con Usuarios
- [ ] Préstamos puede comunicarse con Libros
- [ ] Informes puede comunicarse con Usuarios y Préstamos
- [ ] Timeouts configurados correctamente
- [ ] Manejo de errores en comunicación entre servicios

### 11.4 Monitoreo Post-Deploy (Primera Hora)

#### Métricas a Observar
- [ ] Latencia de endpoints < 500ms (p95)
- [ ] Tasa de error < 1%
- [ ] CPU < 70%
- [ ] Memoria estable
- [ ] Conexiones DB dentro de límites

#### Logs a Revisar
- [ ] Sin errores críticos en logs
- [ ] Requests procesándose correctamente
- [ ] Comunicación entre servicios sin timeouts
- [ ] Validaciones funcionando

#### Alertas Configuradas
- [ ] Health check failures
- [ ] Alta tasa de errores (> 5%)
- [ ] Latencia alta (> 1s p95)
- [ ] Servicios caídos

### 11.5 Validaciones Funcionales Completas (Primera Hora)

#### Flujo Completo End-to-End
1. **Autenticación**:
   - [ ] Login con usuario de prueba → Token JWT válido
   - [ ] Token usado en request autenticado → 200 OK

2. **Gestión de Usuarios**:
   - [ ] Crear usuario → `id: String`, `rol: String`
   - [ ] Listar usuarios paginado → `PageResponseDTO`
   - [ ] Obtener usuario por ID → `id: String`

3. **Catálogo de Libros**:
   - [ ] Listar libros paginado → `PageResponseDTO<LibroDTO>`
   - [ ] Buscar libros con filtros → Resultados correctos
   - [ ] Obtener libro por ID → `id: String`, fechas ISO-8601
   - [ ] Verificar ISBN → Respuesta correcta

4. **Gestión de Préstamos**:
   - [ ] Crear préstamo → `id: String`, stock decrementado
   - [ ] Listar préstamos de usuario → Paginado, `id: String`
   - [ ] Renovar préstamo → Estado actualizado
   - [ ] Devolver préstamo → Stock incrementado, estado `devuelto`
   - [ ] Validar duplicados → Error `CONFLICT` si aplica

5. **Notificaciones**:
   - [ ] Crear notificación → `id: String`
   - [ ] Listar notificaciones de usuario → Paginado
   - [ ] Marcar como leída → Estado actualizado

### 11.6 Plan de Rollback

#### Condiciones para Rollback
- Health checks fallan después de 3 intentos
- Tasa de error > 10% en primeros 15 minutos
- Breaking change detectado que afecta Android
- Error crítico en lógica de negocio
- Problemas de comunicación entre servicios no resueltos

#### Proceso de Rollback

**Paso 1: Detener Despliegue**
- [ ] Detener despliegue de servicios restantes (si en progreso)
- [ ] Notificar al equipo

**Paso 2: Rollback por Servicio (Orden inverso)**
1. **Informes** → Versión anterior
2. **Notificaciones** → Versión anterior
3. **Préstamos** → Versión anterior
4. **Libros** → Versión anterior
5. **Usuarios** → Versión anterior

**Paso 3: Validación Post-Rollback**
- [ ] Health checks OK
- [ ] Endpoints básicos funcionan
- [ ] Flujo completo funciona
- [ ] Datos consistentes

**Paso 4: Análisis Post-Mortem**
- [ ] Identificar causa raíz
- [ ] Documentar lecciones aprendidas
- [ ] Plan de corrección
- [ ] Re-intentar despliegue con correcciones

#### Scripts de Rollback
- Script por servicio para rollback automático
- Backup de configuración antes de deploy
- Restore de base de datos si necesario
- Validación automática post-rollback

### 11.7 Checklist de Validación Final

#### Antes de Marcar como "Desplegado Exitosamente"
- [ ] Todos los servicios en estado UP
- [ ] Todos los health checks pasando
- [ ] Flujo completo end-to-end funciona
- [ ] Tests de contrato pasan
- [ ] Métricas dentro de rangos normales
- [ ] Sin errores críticos en logs
- [ ] Documentación actualizada
- [ ] Equipo Android notificado
- [ ] Monitoreo activo configurado

## 12. Criterios de Aceptación

### Técnicos
- [ ] OpenAPI v1 refleja exactamente modelos Android (nombres, tipos, nullability, enums, fechas)
- [ ] Todos los servicios responden con modelo de error canónico
- [ ] Paginación uniforme en todos los listados
- [ ] Reglas de stock/estados funcionan y están documentadas
- [ ] Datos semilla consistentes disponibles en dev/test
- [ ] Health, readiness y métricas operativas

### Funcionales
- [ ] App Android puede consumir todos los endpoints sin errores de tipo
- [ ] Fechas se muestran correctamente en Android
- [ ] Paginación funciona en listados
- [ ] Errores se muestran con mensajes claros
- [ ] Flujo completo de préstamo funciona

## 13. Próximos Pasos

1. **Aprobar este plan** y definir prioridades
2. **Iniciar Fase 1**: Fundación (DTOs base, errores, paginación)
3. **Validar con equipo Android** los modelos propuestos
4. **Iterar** según feedback

---

**Nota**: Este plan prioriza compatibilidad sin romper la app actual. Cambios mayores se planifican para v2 con migración gradual.

