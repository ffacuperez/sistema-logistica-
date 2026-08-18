package tp.bakend.ms_logistica.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import tp.bakend.ms_logistica.service.maps.GeoService;
import tp.bakend.ms_logistica.service.Clients.InventarioRestClient;
import tp.bakend.ms_logistica.repository.TarifaRepository;
import tp.bakend.ms_logistica.repository.DepositoRepository;
import tp.bakend.ms_logistica.dto.CalculoTarifaDTO;
import tp.bakend.ms_logistica.dto.CamionDTO;
import tp.bakend.ms_logistica.dto.ContenedorDTO;
import tp.bakend.ms_logistica.dto.maps.DistanciaDTO;
import tp.bakend.ms_logistica.model.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * TEST COMPLETO PARA TARIFA SERVICE
 * ================================
 * 
 * Valida la funcionalidad del TarifaService comparando:
 * - Cálculos estimados (usando promedios de camiones)
 * - Cálculos reales (usando camiones específicos y fechas)
 * - Integración con Google Maps API
 */
class TarifaServiceTest {

    @Mock
    private TarifaRepository tarifaRepository;
    
    @Mock
    private DepositoRepository depositoRepository;
    
    @Mock
    private InventarioRestClient inventarioRestClient;
    
    @Mock
    private GeoService geoService;
    
    private TarifaService tarifaService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        tarifaService = new TarifaService(tarifaRepository, depositoRepository, inventarioRestClient, geoService);
    }

    /**
     * TEST PRINCIPAL: COMPARACIÓN ESTIMADO vs REAL
     * ===========================================
     * 
     * Este test valida la diferencia entre:
     * - Cálculo ESTIMADO: Usa promedio de múltiples camiones disponibles
     * - Cálculo REAL: Usa camión específico asignado con fechas reales
     */
    @Test
    void testCompararCalculoEstimadoVsReal() throws Exception {
        System.out.println("\n🚛 TEST: COMPARACIÓN ESTIMADO vs REAL");
        System.out.println("======================================");
        
        // === PREPARAR DATOS DE PRUEBA ===
        ContenedorDTO contenedor = crearContenedorPrueba();
        List<CamionDTO> flota = crearFlotaCamiones();
        
        // === CONFIGURAR MOCKS ===
        configurarMocksTarifas();
        configurarMocksInventario(flota);
        configurarMockGoogleMaps();
        
        // === CREAR RUTA ÚNICA ===
        Ruta ruta = crearRutaPrueba();
        
        System.out.println("📦 Contenedor: " + contenedor.getPeso() + "kg, " + contenedor.getVolumen() + "m³");
        System.out.println("🚚 Flota disponible: " + flota.size() + " camiones");
        
        // === CÁLCULO ESTIMADO ===
        CalculoTarifaDTO estimado = tarifaService.calcularTarifaCompleta(ruta, contenedor, false);
        
        // === PREPARAR PARA CÁLCULO REAL ===
        configurarTramoParaCalculoReal(ruta);
        
        // === CÁLCULO REAL ===
        CalculoTarifaDTO real = tarifaService.calcularTarifaCompleta(ruta, contenedor, true);
        
        // === VERIFICACIONES ===
        verificarCalculos(estimado, real);
        
        // === MOSTRAR COMPARACIÓN ===
        mostrarComparacionCompleta(estimado, real);
        
        // === VERIFICAR USO DE GOOGLE MAPS ===
        verify(geoService, atLeastOnce()).calcularDistancia(any(), any());
        
        System.out.println("✅ TEST COMPARACIÓN ESTIMADO vs REAL - COMPLETADO");
    }

    /**
     * TEST: INTEGRACIÓN GOOGLE MAPS
     * =============================
     * 
     * Verifica que el servicio use correctamente la API de Google Maps
     */
    @Test
    void testIntegracionGoogleMaps() throws Exception {
        System.out.println("\n🗺️ TEST: INTEGRACIÓN GOOGLE MAPS");
        System.out.println("=================================");
        
        // === DATOS DE PRUEBA ===
        ContenedorDTO contenedor = crearContenedorPrueba();
        CamionDTO camion = crearCamionEstandar();
        
        // === MOCK GOOGLE MAPS CON DATOS ESPECÍFICOS ===
        DistanciaDTO respuestaGoogle = new DistanciaDTO();
        respuestaGoogle.setOrigen("Buenos Aires Centro");
        respuestaGoogle.setDestino("Córdoba Capital");
        respuestaGoogle.setKilometros("180 km");
        respuestaGoogle.setDuracionTexto("3 hours 45 mins");
        
        when(geoService.calcularDistancia("Buenos Aires Centro", "Córdoba Capital"))
            .thenReturn(respuestaGoogle);
        
        // === CONFIGURAR MOCKS ===
        configurarMocksTarifas();
        when(inventarioRestClient.obtenerCamionesDisponibles())
            .thenReturn(Arrays.asList(camion));
        
        // === CREAR RUTA SIN DISTANCIA PRE-CALCULADA ===
        Ruta ruta = crearRutaSinDistancia();
        
        // === EJECUTAR CÁLCULO ===
        CalculoTarifaDTO resultado = tarifaService.calcularTarifaCompleta(ruta, contenedor, false);
        
        // === VERIFICACIONES ===
        assertNotNull(resultado);
        assertEquals(180.0, resultado.getKilometrosTotales(), "Debe usar distancia de Google Maps");
        assertTrue(resultado.getTiempoTotalHoras() >= 4, "Debe usar tiempo de Google Maps (3h 45min -> 4h)");
        
        // Verificar que Google Maps fue llamado
        verify(geoService, times(1)).calcularDistancia("Buenos Aires Centro", "Córdoba Capital");
        
        System.out.println("📏 Distancia Google Maps: " + resultado.getKilometrosTotales() + " km");
        System.out.println("⏱️ Tiempo Google Maps: " + resultado.getTiempoTotalHoras() + " horas");
        System.out.println("💰 Costo calculado: $" + String.format("%.2f", resultado.getCostoTotal()));
        
        System.out.println("✅ TEST GOOGLE MAPS - COMPLETADO");
    }

    // === MÉTODOS AUXILIARES DE CREACIÓN ===
    
    private ContenedorDTO crearContenedorPrueba() {
        return new ContenedorDTO(1, "estándar", 1200.0, 15.0, "ocupado");
    }
    
    private List<CamionDTO> crearFlotaCamiones() {
        // Camión Económico
        CamionDTO economico = new CamionDTO();
        economico.setIdCamion(1);
        economico.setDominio("ECO001");
        economico.setCapacidadPeso(2000.0);
        economico.setCapacidadVolumen(25.0);
        economico.setCostoKm(500.0);
        economico.setConsumoCombustible(0.10);
        economico.setDisponible(true);
        
        // Camión Premium (MÁS CARO)
        CamionDTO premium = new CamionDTO();
        premium.setIdCamion(2);
        premium.setDominio("PREM001");
        premium.setCapacidadPeso(3000.0);
        premium.setCapacidadVolumen(35.0);
        premium.setCostoKm(800.0);
        premium.setConsumoCombustible(0.15);
        premium.setDisponible(true);
        
        // Camión Estándar
        CamionDTO estandar = new CamionDTO();
        estandar.setIdCamion(3);
        estandar.setDominio("STD001");
        estandar.setCapacidadPeso(2500.0);
        estandar.setCapacidadVolumen(30.0);
        estandar.setCostoKm(650.0);
        estandar.setConsumoCombustible(0.12);
        estandar.setDisponible(true);
        
        return Arrays.asList(economico, premium, estandar);
    }
    
    private CamionDTO crearCamionEstandar() {
        CamionDTO camion = new CamionDTO();
        camion.setIdCamion(1);
        camion.setDominio("STD123");
        camion.setCapacidadPeso(2000.0);
        camion.setCapacidadVolumen(20.0);
        camion.setCostoKm(600.0);
        camion.setConsumoCombustible(0.12);
        camion.setDisponible(true);
        return camion;
    }
    
    private Ruta crearRutaPrueba() {
        Ruta ruta = new Ruta();
        ruta.setCantidadTramos(1);
        
        Tramo tramo = new Tramo();
        tramo.setIdTramo(1);
        tramo.setIdCamion(2); // Asignar camión Premium para el cálculo real
        tramo.setOrigen(new Ubicacion("Buenos Aires Centro", "-34.6037", "-58.3816"));
        tramo.setDestino(new Ubicacion("Córdoba Capital", "-31.4201", "-64.1888"));
        
        ruta.setTramos(Arrays.asList(tramo));
        return ruta;
    }
    
    private Ruta crearRutaSinDistancia() {
        Ruta ruta = new Ruta();
        ruta.setCantidadTramos(1);
        
        Tramo tramo = new Tramo();
        tramo.setIdTramo(1);
        tramo.setIdCamion(1);
        tramo.setOrigen(new Ubicacion("Buenos Aires Centro", "-34.6037", "-58.3816"));
        tramo.setDestino(new Ubicacion("Córdoba Capital", "-31.4201", "-64.1888"));
        // NO establecer distanciaEstimada para forzar uso de Google Maps
        
        ruta.setTramos(Arrays.asList(tramo));
        return ruta;
    }
    
    // === MÉTODOS AUXILIARES DE CONFIGURACIÓN ===
    
    private void configurarMocksTarifas() {
        when(tarifaRepository.findByDescripcion("Cargo de gestión por tramo"))
            .thenReturn(crearTarifa("Cargo de gestión por tramo", 4000.0));
        when(tarifaRepository.findByDescripcion("Combustible por litro"))
            .thenReturn(crearTarifa("Combustible por litro", 1200.0));
    }
    
    private void configurarMocksInventario(List<CamionDTO> flota) {
        // Para cálculo real: devolver el camión Premium (más caro)
        when(inventarioRestClient.obtenerCamionPorId(2))
            .thenReturn(flota.get(1)); // Camión Premium
            
        // Para cálculo estimado: devolver toda la flota para promediar
        when(inventarioRestClient.obtenerCamionesDisponibles())
            .thenReturn(flota);
    }
    
    private void configurarMockGoogleMaps() throws Exception {
        DistanciaDTO distancia = new DistanciaDTO();
        distancia.setKilometros("150 km");
        distancia.setDuracionTexto("2 hours 30 mins");
        when(geoService.calcularDistancia(any(), any()))
            .thenReturn(distancia);
    }
    
    private void configurarTramoParaCalculoReal(Ruta ruta) {
        Tramo tramo = ruta.getTramos().get(0);
        tramo.setEstadoTramo("FINALIZADO");
        tramo.setFechaHoraInicio(LocalDateTime.now().minusHours(5));
        tramo.setFechaHoraFin(LocalDateTime.now().minusHours(2));
    }
    
    private Tarifa crearTarifa(String descripcion, double valor) {
        Tarifa tarifa = new Tarifa();
        tarifa.setDescripcion(descripcion);
        tarifa.setValor(valor);
        tarifa.setTipo(Tarifa.TipoTarifa.FIJA);
        return tarifa;
    }
    
    // === MÉTODOS AUXILIARES DE VERIFICACIÓN ===
    
    private void verificarCalculos(CalculoTarifaDTO estimado, CalculoTarifaDTO real) {
        // Verificaciones básicas
        assertNotNull(estimado, "El resultado estimado no debe ser nulo");
        assertNotNull(real, "El resultado real no debe ser nulo");
        
        assertTrue(estimado.getCostoTotal() > 0, "El costo estimado debe ser positivo");
        assertTrue(real.getCostoTotal() > 0, "El costo real debe ser positivo");
        
        // Verificar que usan la misma distancia (Google Maps)
        assertEquals(estimado.getKilometrosTotales(), real.getKilometrosTotales(), 
                    "Ambos cálculos deben usar la misma distancia de Google Maps");
        
        // Verificar que hay diferencia en costos (porque usan diferentes metodologías)
        assertNotEquals(estimado.getCostoTotal(), real.getCostoTotal(), 0.01,
                       "Los costos estimado y real deben ser diferentes");
        
        // El cálculo real debería ser más caro (usa camión Premium vs promedio)
        assertTrue(real.getCostoTotal() > estimado.getCostoTotal(),
                  "El cálculo real debería ser más caro que el estimado en este caso");
    }
    
    private void mostrarComparacionCompleta(CalculoTarifaDTO estimado, CalculoTarifaDTO real) {
        System.out.println("\n📊 COMPARACIÓN DETALLADA:");
        System.out.println("==========================");
        
        // ESTIMADO
        System.out.println("📈 CÁLCULO ESTIMADO (Promedio de 3 camiones):");
        System.out.println("   💰 Costo Total: $" + String.format("%.2f", estimado.getCostoTotal()));
        System.out.println("   📏 Kilómetros: " + estimado.getKilometrosTotales() + " km");
        System.out.println("   ⏱️ Tiempo: " + estimado.getTiempoTotalHoras() + " horas");
        System.out.println("   🛣️ Costo por KM: $" + String.format("%.2f", estimado.getCostosPorKilometro()));
        System.out.println("   ⛽ Combustible: $" + String.format("%.2f", estimado.getCostosCombustible()));
        System.out.println("   🏢 Estadías: $" + String.format("%.2f", estimado.getCostosEstadias()));
        System.out.println("   📋 Gestión: $" + String.format("%.2f", estimado.getCargosGestion()));
        
        // REAL
        System.out.println("📈 CÁLCULO REAL (Camión Premium PREM001):");
        System.out.println("   💰 Costo Total: $" + String.format("%.2f", real.getCostoTotal()));
        System.out.println("   📏 Kilómetros: " + real.getKilometrosTotales() + " km");
        System.out.println("   ⏱️ Tiempo: " + real.getTiempoTotalHoras() + " horas (fechas reales)");
        System.out.println("   🛣️ Costo por KM: $" + String.format("%.2f", real.getCostosPorKilometro()));
        System.out.println("   ⛽ Combustible: $" + String.format("%.2f", real.getCostosCombustible()));
        System.out.println("   🏢 Estadías: $" + String.format("%.2f", real.getCostosEstadias()));
        System.out.println("   📋 Gestión: $" + String.format("%.2f", real.getCargosGestion()));
        
        // DIFERENCIA
        double diferencia = real.getCostoTotal() - estimado.getCostoTotal();
        double porcentaje = (diferencia / estimado.getCostoTotal()) * 100;
        
        System.out.println("💡 ANÁLISIS:");
        System.out.println("   📊 Diferencia: $" + String.format("%.2f", diferencia));
        System.out.println("   📈 Porcentaje: " + String.format("%.1f%%", porcentaje) + 
                         " " + (diferencia > 0 ? "MÁS CARO" : "MÁS BARATO"));
        System.out.println("   🎯 Razón: " + (diferencia > 0 ? 
                         "Camión Premium vs Promedio de flota" : 
                         "Camión económico vs Promedio de flota"));
    }
}
