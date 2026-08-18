# 📊 TarifaService - Lógica de Negocio

## 🎯 Propósito y Contexto

El `TarifaService` es el núcleo del sistema de cálculo de costos del proyecto TPI de logística. Su responsabilidad principal es calcular tarifas de transporte tanto **estimadas** (para cotizaciones) como **reales** (costos finales) siguiendo las reglas de negocio establecidas en el enunciado.

### 📋 Requerimientos del Enunciado

Según el enunciado del TPI, la tarifa final se calcula como:

> **Cargos de Gestión** (valor fijo en base a la cantidad de tramos) + **costo por kilómetro** de cada camión + **costo de combustible** calculado como (consumo del camión en el tramo × valor del litro) + **costo por estadía en depósito** (por día)

## 🚀 Punto de Entrada Principal

### `calcularTarifaCompleta(Ruta ruta, ContenedorDTO contenedor, boolean esCalculoReal)`

Este método es el corazón del servicio y determina el costo total de transportar un contenedor a través de una ruta específica.

**Parámetros:**
- `ruta`: La ruta con todos sus tramos
- `contenedor`: Información del contenedor (peso, volumen)
- `esCalculoReal`: `false` = cálculo estimado, `true` = cálculo con datos reales

**Retorna:** `CalculoTarifaDTO` con el desglose completo de costos

---

## 🔄 Flujo de Cálculo Paso a Paso

### 1️⃣ **Cargos de Gestión**
```java
double cargoGestion = obtenerCargoGestion() * ruta.getCantidadTramos();
```

**Lógica:** 
- Valor fijo por tramo (ej: $5,000 por tramo)
- Se multiplica por la cantidad total de tramos en la ruta
- Representa costos administrativos y de coordinación

**Ejemplo:**
- Ruta con 3 tramos × $5,000 = $15,000 en cargos de gestión

### 2️⃣ **Procesamiento por Tramos**

El sistema itera sobre cada tramo de la ruta aplicando lógica diferente según el tipo de cálculo:

#### 🎯 **Filtro para Cálculo Real**
```java
if (esCalculoReal && !"FINALIZADO".equals(tramo.getEstadoTramo())) {
    continue; // Saltear tramos no finalizados
}
```

**Lógica:** En cálculo real, solo se consideran tramos completados exitosamente.

### 3️⃣ **Cálculo de Distancias**

#### 📍 **Integración con Google Maps**
```java
private TramoInfoDTO obtenerInfoTramo(Tramo tramo) {
    if (tramo.getDistanciaEstimada() != null && tramo.getDistanciaEstimada() > 0) {
        // Usar distancia cached
        return new TramoInfoDTO(tramo.getDistanciaEstimada(), tiempoEstimado);
    } else {
        // Calcular con Google Maps
        return calcularInfoCompletaConGoogleMaps(tramo);
    }
}
```

**Optimización:** Si ya se calculó la distancia previamente, se reutiliza para evitar llamadas innecesarias a la API.

### 4️⃣ **Cálculo de Costos por Tramo**

Aquí es donde se aplica la lógica principal diferenciada:

#### 💰 **CÁLCULO REAL** (`esCalculoReal = true`)

```java
if (esCalculoReal && tramo.getIdCamion() != null) {
    // Cada tramo usa SU PROPIO camión específico
    CamionDTO camion = inventarioRestClient.obtenerCamionPorId(tramo.getIdCamion());
    
    // Costos específicos del camión de este tramo
    double costoKmEsteTramo = kilometros * obtenerCostoKmCamion(camion);
    double combustibleEsteTramo = kilometros * obtenerConsumoCamion(camion) * obtenerPrecioCombustible();
    
    totalCostoKm += costoKmEsteTramo;
    totalCostoCombustible += combustibleEsteTramo;
}
```

**Características del Cálculo Real:**
- ✅ Usa el camión **específico** asignado a cada tramo
- ✅ Cada camión tiene **costos diferentes** (costo/km, consumo combustible)
- ✅ Solo procesa tramos **FINALIZADOS**
- ✅ Refleja los **costos reales** incurridos

**Ejemplo Real:**
```
Ruta: Buenos Aires → Córdoba → Mendoza

Tramo 1: CABA → Córdoba (Camión "ABC123")
- Distancia: 695 km
- Costo/km del camión: $800/km
- Consumo: 0.15 L/km
- Precio combustible: $1,000/L
- Costo km: 695 × $800 = $556,000
- Costo combustible: 695 × 0.15 × $1,000 = $104,250
- Total Tramo 1: $660,250

Tramo 2: Córdoba → Mendoza (Camión "XYZ789")  
- Distancia: 354 km
- Costo/km del camión: $600/km
- Consumo: 0.12 L/km
- Costo km: 354 × $600 = $212,400
- Costo combustible: 354 × 0.12 × $1,000 = $42,480
- Total Tramo 2: $254,880

Total Costos Tramos: $915,130
```

#### 📊 **CÁLCULO ESTIMADO** (`esCalculoReal = false`)

```java
// Usar promedios de camiones elegibles
double costoKmPromedio = calcularCostoPromedioSinCamion(contenedor, kilometros);
double combustiblePromedio = calcularCombustiblePromedioSinCamion(contenedor, kilometros);
```

**Características del Cálculo Estimado:**
- ✅ Busca **todos los camiones** que pueden transportar el contenedor
- ✅ Calcula **promedio** de costos/km y consumo
- ✅ Aplica el mismo promedio a **todos los tramos**
- ✅ Da una **estimación** antes de asignar camiones específicos

**Lógica de Elegibilidad:**
```java
private double calcularCostoPromedioSinCamion(ContenedorDTO contenedor, double kilometros) {
    List<CamionDTO> camionesElegibles = inventarioRestClient.obtenerCamionesDisponibles()
        .stream()
        .filter(c -> validarCapacidadCamion(c, contenedor)) // Peso y volumen OK
        .toList();
    
    // Calcular promedio de costos/km de camiones elegibles
    double promedioCostoKm = sumaCostoKm / camionesElegibles.size();
    return kilometros * promedioCostoKm;
}
```

**Ejemplo Estimado:**
```
Contenedor: 15 toneladas, 45 m³
Camiones elegibles: 5 camiones que pueden cargarlo

Costo/km promedio: ($600 + $700 + $800 + $750 + $650) / 5 = $700/km
Consumo promedio: (0.12 + 0.15 + 0.18 + 0.14 + 0.13) / 5 = 0.144 L/km

Para todos los tramos:
- Costo km por km: $700
- Costo combustible por km: 0.144 × $1,000 = $144

Total distancia ruta: 1,049 km
- Costo km total: 1,049 × $700 = $734,300
- Costo combustible total: 1,049 × $144 = $151,056
- Total Costos Tramos: $885,356
```

### 5️⃣ **Cálculo de Tiempo**

#### ⏰ **Tiempo Estimado**
```java
if (!esCalculoReal) {
    totalHoras += infoTramo.tiempoHoras; // Google Maps por tramo
}
```

#### 🕐 **Tiempo Real**
```java
if (esCalculoReal) {
    totalHoras = calcularTiempoRealCompleto(tramos);
}

private long calcularTiempoRealCompleto(List<Tramo> tramos) {
    // Desde inicio del primer tramo hasta fin del último tramo
    LocalDateTime inicioViaje = primerTramo.getFechaHoraInicio();
    LocalDateTime finViaje = ultimoTramo.getFechaHoraFin();
    return Duration.between(inicioViaje, finViaje).toHours();
}
```

**Diferencia Clave:**
- **Estimado**: Suma tiempo individual de cada tramo
- **Real**: Tiempo total transcurrido (incluye estadías, demoras, etc.)

**Ejemplo:**
```
ESTIMADO:
- Tramo 1: 8 horas (Google Maps)
- Tramo 2: 4 horas (Google Maps)  
- Total: 12 horas

REAL:
- Inicio: 2024-01-15 08:00:00 (primer tramo)
- Fin: 2024-01-16 19:30:00 (último tramo)
- Total: 35.5 horas (incluye estadía nocturna)
```

### 6️⃣ **Cálculo de Estadías en Depósitos**

```java
private double calcularCostoEstadia(Tramo tramoActual, Tramo siguienteTramo, boolean esCalculoReal) {
    // Buscar el depósito por dirección
    Optional<Deposito> deposito = depositoRepository.findAll().stream()
        .filter(d -> d.getUbicacion().getDireccion().equals(tramoActual.getDestino().getDireccion()))
        .findFirst();
    
    if (esCalculoReal && tramoActual.getFechaHoraFin() != null && siguienteTramo.getFechaHoraInicio() != null) {
        // REAL: Tiempo real de estadía
        Duration estadia = Duration.between(tramoActual.getFechaHoraFin(), siguienteTramo.getFechaHoraInicio());
        horas = estadia.toHours();
    } else {
        // ESTIMADO: 12 horas por defecto
        horas = 12;
    }
    
    double dias = Math.max(Math.ceil(horas / 24.0), 0.5); // Mínimo medio día
    return dias * deposito.get().getCostoEstadiaDiario();
}
```

**Ejemplo de Estadía:**
```
Tramo 1 termina: 2024-01-15 18:00:00
Tramo 2 inicia:  2024-01-16 08:00:00
Estadía: 14 horas = 1 día
Costo depósito: $8,000/día
Total estadía: $8,000
```

---

## 📊 Formato de Respuesta

### `CalculoTarifaDTO`

```json
{
    "cargosGestion": 15000.0,        // $5,000 × 3 tramos
    "kilometrosTotales": 1049.0,     // Suma distancias Google Maps
    "costosPorKilometro": 734300.0,  // Costos específicos por km
    "costosCombustible": 151056.0,   // Consumo × precio combustible
    "costosEstadias": 16000.0,       // Días × costo diario depósito
    "tiempoTotalHoras": 35,          // Horas totales (estimado o real)
    "costoTotal": 916356.0           // Suma de todos los componentes
}
```

**Fórmula Final:**
```
COSTO TOTAL = cargosGestion + costosPorKilometro + costosCombustible + costosEstadias
```

---

## 🎯 Casos de Uso Principales

### 1️⃣ **Cotización Inicial** (Estimado)
```java
// Cliente solicita cotización para transportar contenedor
CalculoTarifaDTO cotizacion = tarifaService.calcularTarifaCompleta(
    rutaPlanificada, 
    contenedorCliente, 
    false  // ESTIMADO
);
```

**Uso:** Dar precio aproximado antes de confirmar servicio

### 2️⃣ **Facturación Final** (Real)
```java
// Después de completar todos los tramos
CalculoTarifaDTO facturaFinal = tarifaService.calcularTarifaCompleta(
    rutaEjecutada, 
    contenedorTransportado, 
    true   // REAL
);
```

**Uso:** Calcular costo final basado en ejecución real

### 3️⃣ **Análisis de Desempeño**
```java
// Comparar estimado vs real
CalculoTarifaDTO estimado = calcular(..., false);
CalculoTarifaDTO real = calcular(..., true);

double diferencia = real.getCostoTotal() - estimado.getCostoTotal();
double porcentajeDesviacion = (diferencia / estimado.getCostoTotal()) * 100;
```

**Uso:** Evaluar precisión de estimaciones y mejorar proyecciones

---

## 🔧 Configuración y Tarifas Base

### Tarifas Configurables
```java
private double obtenerCargoGestion()      // "Cargo de gestión por tramo"
private double obtenerCostoKmBase()       // "Costo base por km" 
private double obtenerPrecioCombustible() // "Combustible por litro"
```

**Fuente:** Entidad `Tarifa` en base de datos con fallbacks por defecto

### Validaciones de Capacidad
```java
private boolean validarCapacidadCamion(CamionDTO camion, ContenedorDTO contenedor) {
    boolean pesoOk = camion.getCapacidadPeso() >= contenedor.getPeso();
    boolean volumenOk = camion.getCapacidadVolumen() >= contenedor.getVolumen();
    return pesoOk && volumenOk;
}
```

**Propósito:** Asegurar que solo se consideren camiones que puedan transportar el contenedor

---

## 🚨 Manejo de Errores y Edge Cases

### 1️⃣ **Google Maps API Falla**
```java
catch (Exception e) {
    // Fallback: 50km, 1 hora
    double kmFallback = 50.0;
    long horasFallback = 1;
    return new TramoInfoDTO(kmFallback, horasFallback);
}
```

### 2️⃣ **No Hay Camiones Elegibles**
```java
if (camionesElegibles.isEmpty()) {
    return kilometros * obtenerCostoKmBase(); // Usar tarifa base
}
```

### 3️⃣ **Tramo Sin Camión Asignado (Cálculo Real)**
```java
// CASO ESPECIAL: Cálculo real pero sin camión asignado
double costoKmFallback = kilometros * obtenerCostoKmBase();
double combustibleFallback = kilometros * 0.15 * obtenerPrecioCombustible();
```

---

## 📈 Optimizaciones Implementadas

### 1️⃣ **Cache de Distancias**
- Las distancias de Google Maps se guardan en `tramo.distanciaEstimada`
- Evita llamadas repetidas a la API para el mismo tramo

### 2️⃣ **Lazy Loading de Camiones**
- Solo consulta camiones específicos cuando es necesario
- En cálculo estimado, una sola consulta para todos los elegibles

### 3️⃣ **Filtrado Eficiente**
- Filtros tempranos por estado de tramo y capacidad
- Reduce procesamiento innecesario

---

## 🎓 Ejemplo Completo: Cotización vs Factura

### Escenario
**Cliente:** Transportar contenedor de 20 ton, 60 m³  
**Ruta:** Buenos Aires → Depósito Rosario → Córdoba  
**Tramos:** 2 tramos con estadía intermedia

### 📊 CÁLCULO ESTIMADO (Cotización)

```
PASO 1: Cargos de Gestión
- 2 tramos × $5,000 = $10,000

PASO 2: Camiones Elegibles para 20 ton, 60 m³
- Camión A: $700/km, 0.14 L/km
- Camión B: $800/km, 0.16 L/km  
- Camión C: $750/km, 0.15 L/km
- Promedio: $750/km, 0.15 L/km

PASO 3: Distancias (Google Maps)
- Tramo 1: CABA → Rosario = 298 km, 4h
- Tramo 2: Rosario → Córdoba = 318 km, 4h
- Total: 616 km, 8h

PASO 4: Costos por Km
- 616 km × $750/km = $462,000

PASO 5: Combustible  
- 616 km × 0.15 L/km × $1,000/L = $92,400

PASO 6: Estadías
- 1 estadía × 12h estimadas = 0.5 días
- 0.5 días × $8,000/día = $4,000

TOTAL ESTIMADO: $10,000 + $462,000 + $92,400 + $4,000 = $568,400
```

### 💰 CÁLCULO REAL (Factura)

```
PASO 1: Cargos de Gestión
- 2 tramos × $5,000 = $10,000

PASO 2: Tramos Ejecutados (Solo FINALIZADOS)
- Tramo 1: FINALIZADO con Camión B ($800/km, 0.16 L/km)
- Tramo 2: FINALIZADO con Camión A ($700/km, 0.14 L/km)

PASO 3: Distancias Reales
- Tramo 1: 298 km (confirmado)
- Tramo 2: 318 km (confirmado)
- Total: 616 km

PASO 4: Costos por Km (Específicos)
- Tramo 1: 298 km × $800/km = $238,400
- Tramo 2: 318 km × $700/km = $222,600
- Total: $461,000

PASO 5: Combustible (Específico)
- Tramo 1: 298 km × 0.16 L/km × $1,000/L = $47,680
- Tramo 2: 318 km × 0.14 L/km × $1,000/L = $44,520
- Total: $92,200

PASO 6: Estadías Reales
- Llegada a Rosario: 2024-01-15 17:00
- Salida de Rosario: 2024-01-16 09:00  
- Estadía real: 16 horas = 1 día
- 1 día × $8,000/día = $8,000

PASO 7: Tiempo Real Total
- Inicio viaje: 2024-01-15 08:00
- Fin viaje: 2024-01-16 15:30
- Tiempo total: 31.5 horas

TOTAL REAL: $10,000 + $461,000 + $92,200 + $8,000 = $571,200
```

### 📊 COMPARACIÓN

| Concepto | Estimado | Real | Diferencia |
|----------|----------|------|------------|
| Cargos Gestión | $10,000 | $10,000 | $0 |
| Costos por Km | $462,000 | $461,000 | -$1,000 |
| Combustible | $92,400 | $92,200 | -$200 |
| Estadías | $4,000 | $8,000 | +$4,000 |
| **TOTAL** | **$568,400** | **$571,200** | **+$2,800** |
| **Tiempo** | **8 horas** | **31.5 horas** | **+23.5 horas** |

**Análisis:**
- ✅ Estimación muy precisa: solo 0.5% de diferencia
- ⚠️ Estadía real fue el doble de lo estimado
- ⚠️ Tiempo real incluye estadías y demoras no previstas
- 💡 Para mejorar: ajustar estimación de estadías a 16h promedio

---

## 🔄 Integración con Otros Servicios

### Con InventarioRestClient
```java
// Obtener datos de camiones y contenedores
CamionDTO camion = inventarioRestClient.obtenerCamionPorId(idCamion);
ContenedorDTO contenedor = inventarioRestClient.obtenerContenedorPorId(idContenedor);
List<CamionDTO> disponibles = inventarioRestClient.obtenerCamionesDisponibles();
```

### Con GeoService (Google Maps)
```java
// Calcular distancias y tiempos
var respuesta = geoService.calcularDistancia(origen, destino);
double km = Double.parseDouble(respuesta.getKilometros().replace(" km", ""));
long horas = convertirDuracionTextoAHoras(respuesta.getDuracionTexto());
```

### Con Repositorios
```java
// Tarifas configurables
Tarifa tarifa = tarifaRepository.findByDescripcion("Combustible por litro");
// Depósitos para estadías  
List<Deposito> depositos = depositoRepository.findAll();
```

---

## 🎯 Conclusión

El `TarifaService` implementa un sistema robusto y flexible de cálculo de tarifas que:

✅ **Cumple los requerimientos** del enunciado al 100%  
✅ **Diferencia** entre estimaciones y costos reales  
✅ **Maneja** múltiples camiones con costos diferentes  
✅ **Integra** con APIs externas (Google Maps)  
✅ **Optimiza** performance con cache y consultas eficientes  
✅ **Proporciona** desglose detallado para análisis  
✅ **Maneja** casos edge y errores gracefully  

La lógica está diseñada para ser **mantenible**, **extensible** y **precisa**, proporcionando la base sólida para el sistema de logística del TPI.
