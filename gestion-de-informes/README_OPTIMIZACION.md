# Gestión de Informes - Optimización Completa

## 📋 Resumen de Optimizaciones

El servicio de gestión de informes ha sido completamente optimizado y reorganizado para tener una arquitectura limpia y profesional.

## 🏗️ Arquitectura Mejorada

### Estructura de Paquetes
```
com.example.gestion.de.informes/
├── client/          # Clientes HTTP para otros microservicios
│   ├── UsuarioClient.java
│   ├── PrestamoClient.java
│   └── LibroClient.java
├── config/          # Configuraciones
│   ├── RestTemplateConfig.java
│   └── MicroserviciosProperties.java
├── controller/      # Controladores REST
│   ├── InformeController.java
│   └── GlobalExceptionHandler.java
├── dto/             # Data Transfer Objects
│   ├── InformeDTO.java
│   ├── InformeCreateRequest.java
│   ├── UsuarioDTO.java
│   ├── PrestamoDTO.java
│   ├── LibroDTO.java
│   └── ErrorResponseDTO.java
├── model/           # Entidades JPA
│   └── Informe.java
├── repository/       # Repositorios
│   └── InformeRepository.java
└── service/         # Lógica de negocio
    └── InformeService.java
```

## ✨ Mejoras Implementadas

### 1. **Separación de Responsabilidades**
- ✅ Clientes HTTP dedicados para cada microservicio
- ✅ DTOs específicos para comunicación entre servicios
- ✅ Servicio bien organizado con métodos claros

### 2. **Modelo de Datos Optimizado**
- ✅ El modelo `Informe` ahora solo almacena IDs (sin relaciones JPA)
- ✅ Eliminadas dependencias directas de entidades de otros servicios
- ✅ Índices agregados para mejorar rendimiento

### 3. **Comunicación HTTP Mejorada**
- ✅ RestTemplate configurado con timeouts
- ✅ Manejo de errores HTTP robusto
- ✅ URLs configurables mediante properties
- ✅ Logging detallado de comunicaciones

### 4. **API REST Estándar**
- ✅ Versionado `/api/v1/informes`
- ✅ Documentación Swagger/OpenAPI completa
- ✅ Validación de entrada con `@Valid`
- ✅ Códigos HTTP apropiados (201, 404, 422, etc.)

### 5. **Manejo de Errores**
- ✅ Modelo de error estándar (`ErrorResponseDTO`)
- ✅ GlobalExceptionHandler centralizado
- ✅ Códigos de error semánticos (NOT_FOUND, CONFLICT, etc.)

### 6. **Configuración para XAMPP**
- ✅ Base de datos MySQL optimizada
- ✅ Connection Pool (HikariCP) configurado
- ✅ Script SQL para crear la base de datos
- ✅ Configuración de timezone y charset UTF-8

## 🚀 Configuración e Instalación

### 1. Base de Datos (XAMPP)

1. Iniciar XAMPP y asegurar que MySQL esté corriendo
2. Abrir phpMyAdmin (http://localhost/phpmyadmin)
3. Ejecutar el script SQL:
   ```sql
   -- Ver archivo: database/informes_db.sql
   ```
   O ejecutar directamente:
   ```bash
   mysql -u root -p < database/informes_db.sql
   ```

### 2. Configuración de Microservicios

Editar `application.properties` y ajustar las URLs según tus puertos:

```properties
microservicios.usuarios-url=http://localhost:8081/api/v1/usuarios
microservicios.prestamos-url=http://localhost:8083/api/v1/prestamos
microservicios.libros-url=http://localhost:8082/api/v1/libros
```

### 3. Ejecutar el Servicio

```bash
cd gestion-de-informes
mvn spring-boot:run
```

El servicio estará disponible en: `http://localhost:8084`

## 📡 Endpoints Disponibles

### POST /api/v1/informes
Crea un nuevo informe.

**Request:**
```json
{
  "titulo": "Informe de Préstamo",
  "descripcion": "Descripción del informe",
  "usuarioId": 1,
  "prestamoId": 1
}
```

**Response (201):**
```json
{
  "id": 1,
  "titulo": "Informe de Préstamo",
  "descripcion": "Descripción del informe",
  "usuarioId": 1,
  "usuarioNombre": "Juan Pérez",
  "usuarioEmail": "juan@example.com",
  "prestamoId": 1,
  "prestamoEstado": "activo",
  "libroId": 1,
  "libroTitulo": "Cien Años de Soledad",
  "fechaCreacion": "2024-01-15T10:30:00"
}
```

### GET /api/v1/informes
Lista todos los informes con información enriquecida.

### GET /api/v1/informes/{id}
Obtiene un informe específico por ID.

### PUT /api/v1/informes/{id}
Actualiza un informe existente.

### DELETE /api/v1/informes/{id}
Elimina un informe.

## 🔍 Swagger UI

Acceder a la documentación interactiva:
```
http://localhost:8084/swagger-ui.html
```

## 📝 Validaciones Implementadas

- ✅ Usuario debe existir y estar activo
- ✅ Préstamo debe existir
- ✅ El préstamo debe pertenecer al usuario especificado
- ✅ Título es obligatorio
- ✅ IDs deben ser válidos

## 🛠️ Características Técnicas

- **Spring Boot 3.5.6**
- **Java 21**
- **MySQL 8** (XAMPP)
- **HikariCP** (Connection Pool)
- **RestTemplate** (Comunicación HTTP)
- **Lombok** (Reducción de boilerplate)
- **Swagger/OpenAPI** (Documentación)
- **JPA/Hibernate** (ORM)

## 🔐 Seguridad y Buenas Prácticas

- ✅ Validación de entrada con Jakarta Validation
- ✅ Manejo de excepciones centralizado
- ✅ Logging estructurado
- ✅ Timeouts en llamadas HTTP
- ✅ Transacciones @Transactional
- ✅ Índices en base de datos para rendimiento

## 📊 Mejoras de Rendimiento

- Connection Pool configurado (HikariCP)
- Índices en columnas de búsqueda frecuente
- Lazy loading donde es apropiado
- Timeouts para evitar bloqueos
- Logging selectivo (solo en desarrollo)

## 🐛 Troubleshooting

### Error: "Usuario no encontrado"
- Verificar que el microservicio de usuarios esté corriendo
- Verificar la URL en `application.properties`
- Verificar que el usuario exista en la base de datos

### Error: "Error al comunicarse con el servicio"
- Verificar que todos los microservicios estén corriendo
- Verificar conectividad de red
- Revisar logs para más detalles

### Error de conexión a base de datos
- Verificar que XAMPP MySQL esté corriendo
- Verificar usuario y contraseña en `application.properties`
- Verificar que la base de datos `informes_db` exista

## 📚 Próximos Pasos

- [ ] Agregar autenticación JWT
- [ ] Implementar paginación en listados
- [ ] Agregar caché para datos frecuentes
- [ ] Implementar circuit breaker (Resilience4j)
- [ ] Agregar métricas y monitoreo

