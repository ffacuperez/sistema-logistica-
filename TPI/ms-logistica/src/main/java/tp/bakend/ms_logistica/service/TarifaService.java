package tp.bakend.ms_logistica.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import tp.bakend.ms_logistica.dto.CalculoTarifaDTO;
import tp.bakend.ms_logistica.dto.CamionDTO;
import tp.bakend.ms_logistica.dto.ContenedorDTO;
import tp.bakend.ms_logistica.model.Deposito;
import tp.bakend.ms_logistica.model.Ruta;
import tp.bakend.ms_logistica.model.Tarifa;
import tp.bakend.ms_logistica.model.Tramo;
import tp.bakend.ms_logistica.repository.DepositoRepository;
import tp.bakend.ms_logistica.repository.TarifaRepository;
import tp.bakend.ms_logistica.service.Clients.InventarioRestClient;
import tp.bakend.ms_logistica.service.maps.GeoService;

@Service
public class TarifaService {

    private final TarifaRepository tarifaRepository;
    private final DepositoRepository depositoRepository;
    private final InventarioRestClient inventarioRestClient;
    private final GeoService geoService;

    public TarifaService(TarifaRepository tarifaRepository, 
                        DepositoRepository depositoRepository,
                        InventarioRestClient inventarioRestClient, 
                        GeoService geoService) {
        this.tarifaRepository = tarifaRepository;
        this.depositoRepository = depositoRepository;
        this.inventarioRestClient = inventarioRestClient;
        this.geoService = geoService;
    }

    /**
     * Clase auxiliar para devolver distancia y tiempo juntos
     */
    public static class TramoInfoDTO {
        public final double distancia;
        public final long tiempoHoras;
        
        public TramoInfoDTO(double distancia, long tiempoHoras) {
            this.distancia = distancia;
            this.tiempoHoras = tiempoHoras;
        }
    }

    /**
     * CÁLCULO COMPLETO DE TARIFA SEGÚN REQUERIMIENTOS DEL TPI
     */
    public CalculoTarifaDTO calcularTarifaCompleta(Ruta ruta, ContenedorDTO contenedor, boolean esCalculoReal) {
        
        CalculoTarifaDTO resultado = new CalculoTarifaDTO();
        
        // 1. CARGOS DE GESTIÓN - Valor fijo por cantidad de tramos
        double cargoGestion = obtenerCargoGestion() * ruta.getCantidadTramos();
        resultado.setCargosGestion(cargoGestion);
        
        // 2. INICIALIZAR ACUMULADORES
        double totalKilometros = 0.0;
        double totalCostoKm = 0.0;
        double totalCostoCombustible = 0.0;
        double totalEstadias = 0.0;
        long totalHoras = 0;
        
        List<Tramo> tramos = ruta.getTramos();
        
        // 3. PROCESAR TRAMOS SEGÚN TIPO DE CÁLCULO
        for (int i = 0; i < tramos.size(); i++) {
            Tramo tramo = tramos.get(i);
            
            // 🎯 FILTRO PARA CÁLCULO REAL: Solo tramos finalizados
            if (esCalculoReal && !"FINALIZADO".equals(tramo.getEstadoTramo()) && !"COMPLETADO".equals(tramo.getEstadoTramo())) {
                System.out.println("⏭️ Saltando tramo " + tramo.getIdTramo() + " - Estado: " + tramo.getEstadoTramo());
                continue;
            }
            
            // 3.1. OBTENER DISTANCIA Y TIEMPO DEL TRAMO
            TramoInfoDTO infoTramo = obtenerInfoTramo(tramo);
            double kilometros = infoTramo.distancia;
            totalKilometros += kilometros;
            
            // 3.2. CALCULAR COSTOS DEL TRAMO
            if (esCalculoReal && tramo.getIdCamion() != null) {
                // ✅ CÁLCULO REAL: Cada tramo con SU PROPIO CAMIÓN
                CamionDTO camion = inventarioRestClient.obtenerCamionPorId(tramo.getIdCamion());
                
                if (!validarCapacidadCamion(camion, contenedor)) {
                    throw new RuntimeException("El camión " + camion.getDominio() + 
                        " no puede transportar este contenedor por exceso de peso o volumen");
                }
                
                // Cada tramo tiene costos específicos de SU camión
                double costoKmEsteTramo = kilometros * obtenerCostoKmCamion(camion);
                double combustibleEsteTramo = kilometros * obtenerConsumoCamion(camion) * obtenerPrecioCombustible();
                
                totalCostoKm += costoKmEsteTramo;
                totalCostoCombustible += combustibleEsteTramo;
                
                System.out.println("💰 Tramo " + tramo.getIdTramo() + " - Camión " + camion.getDominio() + 
                    ": $" + costoKmEsteTramo + " (km) + $" + combustibleEsteTramo + " (combustible)");
                
                // Guardar total del tramo para referencia
                tramo.setCostoReal(costoKmEsteTramo + combustibleEsteTramo);
                
            } else if (!esCalculoReal) {
                // ✅ CÁLCULO ESTIMADO: Usar promedios de camiones elegibles
                double costoKmPromedio = calcularCostoPromedioSinCamion(contenedor, kilometros);
                double combustiblePromedio = calcularCombustiblePromedioSinCamion(contenedor, kilometros);
                
                totalCostoKm += costoKmPromedio;
                totalCostoCombustible += combustiblePromedio;
                
                System.out.println("📊 Tramo " + tramo.getIdTramo() + " - Estimado: $" + 
                    costoKmPromedio + " (km) + $" + combustiblePromedio + " (combustible)");
                
                // Guardar total del tramo para referencia
                tramo.setCostoAproximado(costoKmPromedio + combustiblePromedio);
                
            } else {
                // ⚠️ CASO ESPECIAL: Cálculo real pero sin camión asignado
                System.out.println("⚠️ Tramo " + tramo.getIdTramo() + " marcado como FINALIZADO pero sin camión asignado");
                // Usar estimado como fallback
                double costoKmFallback = kilometros * obtenerCostoKmBase();
                double combustibleFallback = kilometros * 0.15 * obtenerPrecioCombustible();
                
                totalCostoKm += costoKmFallback;
                totalCostoCombustible += combustibleFallback;
            }
            
            // 3.3. CALCULAR TIEMPO DEL TRAMO (Solo para estimado)
            if (!esCalculoReal) {
                // CÁLCULO ESTIMADO: usar tiempo de Google Maps por tramo
                totalHoras += infoTramo.tiempoHoras;
            }
            // NOTA: Para cálculo real, el tiempo se calcula al final con calcularTiempoRealCompleto()
            
            // 3.4. CALCULAR ESTADÍAS EN DEPÓSITOS
            if (i < tramos.size() - 1) { // No es el último tramo
                Tramo siguienteTramo = tramos.get(i + 1);
                double costoEstadia = calcularCostoEstadia(tramo, siguienteTramo, esCalculoReal);
                totalEstadias += costoEstadia;
            }
        }
        
        // 4. CALCULAR TIEMPO TOTAL REAL DEL VIAJE COMPLETO
        if (esCalculoReal) {
            totalHoras = calcularTiempoRealCompleto(tramos);
        }
        
        // 5. ENSAMBLAR RESULTADO FINAL
        resultado.setKilometrosTotales(totalKilometros);
        resultado.setCostosPorKilometro(totalCostoKm);
        resultado.setCostosCombustible(totalCostoCombustible);
        resultado.setCostosEstadias(totalEstadias);
        resultado.setTiempoTotalHoras(totalHoras);
        
        double costoTotal = cargoGestion + totalCostoKm + totalCostoCombustible + totalEstadias;
        resultado.setCostoTotal(costoTotal);
        
        return resultado;
    }
    
    /**
     * Obtiene los datos del tramo (distancia y tiempo) de Google Maps
     */
    private TramoInfoDTO obtenerInfoTramo(Tramo tramo) {
        if (tramo.getDistanciaEstimada() != null && tramo.getDistanciaEstimada() > 0) {
            // ✅ USAR DISTANCIA YA CALCULADA
            System.out.println("📏 Tramo " + tramo.getIdTramo() + " - Distancia: " + tramo.getDistanciaEstimada() + "km (cached)");
            // Si ya tenemos distancia, estimamos tiempo con 60 km/h como fallback
            long tiempoEstimado = Math.max((long) Math.ceil(tramo.getDistanciaEstimada() / 60.0), 1);
            return new TramoInfoDTO(tramo.getDistanciaEstimada(), tiempoEstimado);
        } else {
            // 🗺️ CALCULAR con Google Maps
            return calcularInfoCompletaConGoogleMaps(tramo);
        }
    }

    /**
     * Calcula distancia y tiempo usando Google Maps (una sola llamada)
     */
    private TramoInfoDTO calcularInfoCompletaConGoogleMaps(Tramo tramo) {
        try {
            var respuesta = geoService.calcularDistancia(
                tramo.getOrigen().getDireccion(),
                tramo.getDestino().getDireccion()
            );
            
            // Extraer distancia
            String kmString = respuesta.getKilometros().replace(" km", "");
            double km = Double.parseDouble(kmString);
            
            // Extraer tiempo
            long horas = convertirDuracionTextoAHoras(respuesta.getDuracionTexto());
            
            System.out.println("🗺️ Google Maps - Tramo " + tramo.getIdTramo() + ": " + km + "km, " + horas + "h (" + respuesta.getDuracionTexto() + ")");
            
            // Guardar distancia para futuros usos
            tramo.setDistanciaEstimada(km);
            
            return new TramoInfoDTO(km, horas);
            
        } catch (Exception e) {
            System.out.println("⚠️ Error con Google API para tramo " + tramo.getIdTramo() + ": " + e.getMessage());
            // Fallback: 50km, 1 hora
            double kmFallback = 50.0;
            long horasFallback = 1;
            tramo.setDistanciaEstimada(kmFallback);
            return new TramoInfoDTO(kmFallback, horasFallback);
        }
    }

    /**
     * Convierte texto de duración de Google Maps a horas
     * Ejemplos: "2 hours 30 mins" -> 3, "45 mins" -> 1, "3 hours" -> 3
     */
    private long convertirDuracionTextoAHoras(String duracionTexto) {
        if (duracionTexto == null || duracionTexto.trim().isEmpty()) {
            return 1; // Fallback mínimo
        }
        
        try {
            double totalHoras = 0.0;
            String texto = duracionTexto.toLowerCase();
            
            // Extraer horas
            if (texto.contains("hour")) {
                String[] partes = texto.split("hour");
                String parteHoras = partes[0].trim();
                String[] palabras = parteHoras.split(" ");
                for (String palabra : palabras) {
                    try {
                        totalHoras += Double.parseDouble(palabra.trim());
                        break;
                    } catch (NumberFormatException ignored) {}
                }
            }
            
            // Extraer minutos
            if (texto.contains("min")) {
                String[] partes = texto.split("min");
                String parteMinutos = partes[0].trim();
                String[] palabras = parteMinutos.split(" ");
                for (int i = palabras.length - 1; i >= 0; i--) {
                    try {
                        double minutos = Double.parseDouble(palabras[i].trim());
                        totalHoras += minutos / 60.0;
                        break;
                    } catch (NumberFormatException ignored) {}
                }
            }
            
            return Math.max((long) Math.ceil(totalHoras), 1);
            
        } catch (Exception e) {
            System.out.println("⚠️ Error parseando duración '" + duracionTexto + "': " + e.getMessage());
            return 1; // Fallback
        }
    }
    
    private double calcularCostoEstadia(Tramo tramoActual, Tramo siguienteTramo, boolean esCalculoReal) {
        // Buscar el depósito donde se hace la estadía por dirección
        Optional<Deposito> deposito = depositoRepository.findAll().stream()
            .filter(d -> d.getUbicacion() != null && 
                        d.getUbicacion().getDireccion() != null &&
                        d.getUbicacion().getDireccion().equals(tramoActual.getDestino().getDireccion()))
            .findFirst();
        
        if (!deposito.isPresent()) {
            System.out.println("⚠️ No se encontró depósito para estadía en: " + tramoActual.getDestino().getDireccion());
            return 0.0;
        }
        
        long horas;
        if (esCalculoReal && tramoActual.getFechaHoraFin() != null && siguienteTramo.getFechaHoraInicio() != null) {
            // ✅ REAL: Usar fechas reales de llegada y salida
            Duration estadia = Duration.between(tramoActual.getFechaHoraFin(), siguienteTramo.getFechaHoraInicio());
            horas = estadia.toHours();
        } else {
            // ⚡ ESTIMADO: 12 horas promedio por defecto
            horas = 12;
        }
        
        // Convertir a días (redondear hacia arriba)
        double dias = Math.max(Math.ceil(horas / 24.0), 0.5); // Mínimo medio día
        System.out.println("🏗️ Estadía en " + deposito.get().getNombre() + ": " + horas + "h (" + dias + " días) = $" + (dias * deposito.get().getCostoEstadiaDiario()));
        return dias * deposito.get().getCostoEstadiaDiario();
    }
    
    private boolean validarCapacidadCamion(CamionDTO camion, ContenedorDTO contenedor) {
        if (camion == null || contenedor == null) return false;
        
        boolean pesoOk = camion.getCapacidadPeso() >= contenedor.getPeso();
        boolean volumenOk = camion.getCapacidadVolumen() >= contenedor.getVolumen();
        
        return pesoOk && volumenOk;
    }
    
    private double calcularCostoPromedioSinCamion(ContenedorDTO contenedor, double kilometros) {
        List<CamionDTO> camionesElegibles = inventarioRestClient.obtenerCamionesDisponibles()
            .stream()
            .filter(c -> validarCapacidadCamion(c, contenedor))
            .toList();
        
        if (camionesElegibles.isEmpty()) {
            return kilometros * obtenerCostoKmBase();
        }
        
        double sumaCostoKm = 0.0;
        for (CamionDTO camion : camionesElegibles) {
            sumaCostoKm += obtenerCostoKmCamion(camion);
        }
        
        double promedioCostoKm = sumaCostoKm / camionesElegibles.size();
        return kilometros * promedioCostoKm;
    }
    
    private double calcularCombustiblePromedioSinCamion(ContenedorDTO contenedor, double kilometros) {
        List<CamionDTO> camionesElegibles = inventarioRestClient.obtenerCamionesDisponibles()
            .stream()
            .filter(c -> validarCapacidadCamion(c, contenedor))
            .toList();
        
        if (camionesElegibles.isEmpty()) {
            return kilometros * 0.15 * obtenerPrecioCombustible();
        }
        
        double sumaConsumo = 0.0;
        for (CamionDTO camion : camionesElegibles) {
            sumaConsumo += obtenerConsumoCamion(camion);
        }
        
        double promedioConsumo = sumaConsumo / camionesElegibles.size();
        return kilometros * promedioConsumo * obtenerPrecioCombustible();
    }
    
    // =================
    // OBTENCIÓN DE TARIFAS BASE
    // =================
    
    private double obtenerCargoGestion() {
        Tarifa tarifa = tarifaRepository.findByDescripcion(Tarifa.DESC_CARGO_GESTION);
        if (tarifa != null) {
            return tarifa.getValor();
        }
        return Tarifa.obtenerValorPorDefecto(Tarifa.DESC_CARGO_GESTION);
    }
    
    private double obtenerCostoKmBase() {
        Tarifa tarifa = tarifaRepository.findByDescripcion(Tarifa.DESC_COSTO_KM_BASE);
        if (tarifa != null) {
            return tarifa.getValor();
        }
        return Tarifa.obtenerValorPorDefecto(Tarifa.DESC_COSTO_KM_BASE);
    }
    
    private double obtenerPrecioCombustible() {
        Tarifa tarifa = tarifaRepository.findByDescripcion(Tarifa.DESC_COMBUSTIBLE);
        if (tarifa != null) {
            return tarifa.getValor();
        }
        return Tarifa.obtenerValorPorDefecto(Tarifa.DESC_COMBUSTIBLE);
    }
    
    private double obtenerCostoKmCamion(CamionDTO camion) {
        if (camion.getCostoKm() > 0) {
            return camion.getCostoKm();
        }
        return obtenerCostoKmBase();
    }
    
    private double obtenerConsumoCamion(CamionDTO camion) {
        if (camion.getConsumoCombustible() > 0) {
            return camion.getConsumoCombustible();
        }
        return 0.15; // 0.15 L/km por defecto
    }
    
    /**
     * Calcula el tiempo real total del viaje completo
     * Desde el inicio del primer tramo hasta el fin del último tramo FINALIZADO
     */
    private long calcularTiempoRealCompleto(List<Tramo> tramos) {
        List<Tramo> tramosFinalizados = tramos.stream()
            .filter(t -> "FINALIZADO".equals(t.getEstadoTramo()) || "COMPLETADO".equals(t.getEstadoTramo()))
            .filter(t -> t.getFechaHoraInicio() != null && t.getFechaHoraFin() != null)
            .sorted((t1, t2) -> t1.getFechaHoraInicio().compareTo(t2.getFechaHoraInicio()))
            .toList();
        
        if (tramosFinalizados.isEmpty()) {
            System.out.println("⚠️ No hay tramos finalizados con fechas para calcular tiempo real");
            return 0;
        }
        
        // Tiempo total = Desde inicio del primer tramo hasta fin del último tramo
        LocalDateTime inicioViaje = tramosFinalizados.get(0).getFechaHoraInicio();
        LocalDateTime finViaje = tramosFinalizados.get(tramosFinalizados.size() - 1).getFechaHoraFin();
        
        Duration tiempoTotalViaje = Duration.between(inicioViaje, finViaje);
        long horasReales = tiempoTotalViaje.toHours();
        
        System.out.println("🕐 Tiempo real total del viaje: " + horasReales + "h " +
            "(desde " + inicioViaje + " hasta " + finViaje + ")");
        
        return horasReales;
    }
}
