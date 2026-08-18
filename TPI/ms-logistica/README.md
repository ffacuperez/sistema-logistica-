# 🚛 MS-Logística - Sistema de Gestión Logística

Microservicio para la gestión de solicitudes de transporte, rutas, tarifas y depósitos con integración de Google Maps.

## 🚀 Configuración Rápida

### Requisitos Previos
- **Java 17+**
- **Maven 3.6+**
- **PostgreSQL** (recomendado via Docker)
- **Keycloak** (para autenticación JWT)

### 1. Base de Datos PostgreSQL

#### Opción A: Con Docker (Recomendado)
```bash
# Levantar PostgreSQL con datos iniciales
docker run --name postgres-logistica \
  -e POSTGRES_DB=ms_logistica \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=123 \
  -p 5433:5432 \
  -v $(pwd)/src/main/resources/database/init-logistica.sql:/docker-entrypoint-initdb.d/init.sql \
  -d postgres:16
```

#### Opción B: PostgreSQL Local
```sql
-- Crear base de datos
CREATE DATABASE ms_logistica;

-- Ejecutar script de inicialización
\i src/main/resources/database/init-logistica.sql
```

### 2. Configuración de Keycloak (Opcional)

Si no tienes Keycloak configurado, puedes usar el modo de desarrollo:

```yaml
# En application.yml, cambiar a:
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: # Comentar o dejar vacío para desarrollo
```

### 3. Ejecutar el Microservicio

```bash
# Compilar y ejecutar
mvn clean spring-boot:run

# O compilar JAR y ejecutar
mvn clean package
java -jar target/ms-logistica-0.0.1-SNAPSHOT.jar
```

El microservicio estará disponible en: **http://localhost:8081**

## 🔍 Verificación

### Endpoints Públicos (Sin autenticación)
```bash
# Test básico de conectividad
curl http://localhost:8081/public/ping
# Respuesta esperada: "pong-public-logistica"

# Health check
curl http://localhost:8081/actuator/health
```

### Endpoints Protegidos (Requieren JWT)
```bash
# Obtener todas las tarifas
curl -H "Authorization: Bearer YOUR_JWT_TOKEN" http://localhost:8081/api/tarifas

# Obtener todos los depósitos
curl -H "Authorization: Bearer YOUR_JWT_TOKEN" http://localhost:8081/api/depositos

# Obtener todas las rutas
curl -H "Authorization: Bearer YOUR_JWT_TOKEN" http://localhost:8081/api/rutas
```

## 📊 Datos Precargados

La base de datos incluye datos de prueba:

### Tarifas (10 registros)
- Cargo de gestión por tramo: $5,000
- Costo base por km: $500
- Combustible por litro: $1,000
- Costo diario depósito: $8,000
- Seguro, peajes, mantenimiento, etc.

### Depósitos (10 ubicaciones)
- Buenos Aires, Córdoba, Rosario, Mendoza
- Tucumán, Mar del Plata, Bahía Blanca, etc.
- Con coordenadas GPS reales de Argentina

### Solicitudes y Rutas
- 10 solicitudes de ejemplo
- Estados: BORRADOR, PROGRAMADA, EN_TRANSITO, ENTREGADA
- Rutas con múltiples tramos y depósitos intermedios

## 🗺️ Integración Google Maps

### Configuración API Key
```yaml
# application.yml
google:
  maps:
    apikey: YOUR_GOOGLE_MAPS_API_KEY
    baseurl: https://maps.googleapis.com
```

### Funcionalidades
- ✅ Cálculo de distancias entre ubicaciones
- ✅ Geocodificación de direcciones
- ✅ Optimización de rutas
- ✅ Comparación de costos estimados vs reales

## 🔐 Seguridad y Autenticación

### Configuración con Keycloak
```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8084/realms/tpi
```

### Roles Implementados
- **operador**: Acceso a endpoints básicos
- **admin**: Acceso completo (futuro)

### Endpoints Protegidos
- `/api/tarifas/**` - Gestión de tarifas
- `/api/depositos/**` - Gestión de depósitos  
- `/api/solicitudes/**` - Gestión de solicitudes
- `/api/rutas/**` - Gestión de rutas
- `/api/tramos/**` - Gestión de tramos

### Endpoints Públicos
- `/public/**` - Endpoints de testing
- `/actuator/health` - Health checks

## 🧪 Testing

### Ejecutar Tests
```bash
# Todos los tests
mvn test

# Test específico de TarifaService
mvn test -Dtest=TarifaServiceTest

# Test con perfil de integración
mvn test -Dspring.profiles.active=test
```

### Test Principal: TarifaServiceTest
- ✅ Comparación estimado vs real
- ✅ Integración Google Maps
- ✅ Cálculos de tarifas
- ✅ Validación de datos PostgreSQL

## 📁 Estructura del Proyecto

```
src/main/java/tp/bakend/ms_logistica/
├── 📂 config/           # Configuraciones (Security, DataLoader, etc.)
├── 📂 controller/       # REST Controllers
├── 📂 dto/             # Data Transfer Objects
├── 📂 model/           # Entidades JPA
├── 📂 repository/      # Repositorios Spring Data JPA
└── 📂 service/         # Lógica de negocio

src/main/resources/
├── 📄 application.yml          # Configuración principal
└── 📂 database/
    └── 📄 init-logistica.sql   # Script inicialización BD
```

## 🔧 Configuración de Base de Datos

### Propiedades de Conexión
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5433/ms_logistica
    username: postgres
    password: 123
    driver-class-name: org.postgresql.Driver
  
  jpa:
    hibernate:
      ddl-auto: update  # Crea/actualiza tablas automáticamente
    properties:
      hibernate.format_sql: true
```

### Variables de Entorno (Opcional)
```bash
export DB_URL=jdbc:postgresql://localhost:5433/ms_logistica
export DB_USERNAME=postgres
export DB_PASSWORD=123
export GOOGLE_MAPS_API_KEY=your_api_key_here
export KEYCLOAK_ISSUER_URI=http://localhost:8084/realms/tpi
```

## 📋 Funcionalidades Principales

### ✅ Gestión de Tarifas
- CRUD completo de tarifas
- Tipos: FIJA y VARIABLE
- Cálculos automáticos de costos

### ✅ Gestión de Depósitos
- CRUD de depósitos con ubicaciones GPS
- Costos de estadía diarios
- Integración con rutas

### ✅ Gestión de Solicitudes
- Estados del ciclo de vida
- Cálculos de costos estimados
- Seguimiento de costos reales

### ✅ Planificación de Rutas
- Rutas con múltiples tramos
- Optimización con Google Maps
- Depósitos intermedios

### ✅ Google Maps Integration
- Cálculo de distancias reales
- Comparación estimado vs real
- Geocodificación automática

## 🚨 Solución de Problemas

### Error de Conexión a BD
```bash
# Verificar PostgreSQL
docker ps | grep postgres
# o para instalación local
sudo systemctl status postgresql
```

### Error de Autenticación JWT
```bash
# Verificar Keycloak
curl http://localhost:8084/realms/tpi
```

### Error Google Maps
- Verificar API Key en `application.yml`
- Confirmar que la API esté habilitada en Google Cloud Console

## 👥 Información de Contacto

Para preguntas sobre la implementación o configuración adicional, consultar la documentación del proyecto principal.

---

**🎉 ¡El microservicio está listo para desarrollo!**
