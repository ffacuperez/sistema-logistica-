package tp.bakend.ms_logistica.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import tp.bakend.ms_logistica.dto.ruta.RutaTentativaDTO;
import tp.bakend.ms_logistica.dto.ruta.TramoTentativoDTO;
import tp.bakend.ms_logistica.model.Ruta;
import tp.bakend.ms_logistica.model.Tramo;
import tp.bakend.ms_logistica.repository.RutaRepository;
import tp.bakend.ms_logistica.service.maps.GeoService;

@Service
@RequiredArgsConstructor
public class RutaTentativaService {

    private final RutaRepository rutaRepository;
    private final GeoService geoService;
    /**
     * REGLA DE NEGOCIO CORRECTA: Buscar rutas tentativas desde la BASE DE DATOS
     * 
     * El sistema debe buscar rutas ya existentes en la BD que tengan el mismo origen y destino,
     * no generar rutas dinámicamente. Cada ruta tiene diferentes tramos y combinaciones de depósitos.
     */
    public List<RutaTentativaDTO> calcularRutasTentativas(String origen, String destino) throws Exception {
        List<RutaTentativaDTO> rutasTentativas = new ArrayList<>();
        
        // 🔍 BUSCAR RUTAS EN BASE DE DATOS que coincidan con origen y destino
        List<Ruta> rutasExistentes = buscarRutasPorOrigenDestino(origen, destino);
        
        System.out.println("📋 BÚSQUEDA RUTAS TENTATIVAS:");
        System.out.println("   Origen solicitado: " + origen);
        System.out.println("   Destino solicitado: " + destino);
        System.out.println("   Rutas encontradas en BD: " + rutasExistentes.size());
        
        // 🔄 CONVERTIR RUTAS DE BD A DTOs TENTATIVAS
        for (Ruta ruta : rutasExistentes) {
            try {
                RutaTentativaDTO rutaTentativa = convertirRutaADTO(ruta);
                rutasTentativas.add(rutaTentativa);
                
                System.out.println("   ✅ Ruta ID " + ruta.getIdRuta() + ": " + 
                                  ruta.getCantidadTramos() + " tramos, " + 
                                  ruta.getCantidadDepositos() + " depósitos");
            } catch (Exception e) {
                System.err.println("   ❌ Error procesando ruta ID " + ruta.getIdRuta() + ": " + e.getMessage());
            }
        }
        
        // � VALIDAR QUE EXISTAN RUTAS VÁLIDAS
        if (rutasTentativas.isEmpty()) {
            String mensaje = "No existen rutas registradas en el sistema para el trayecto solicitado: " + origen + " → " + destino;
            System.out.println("   ❌ " + mensaje);
            throw new Exception(mensaje + ". Por favor, contacte al administrador para registrar nuevas rutas.");
        }
        
        // �📊 ORDENAR POR COSTO TOTAL (más baratas primero)
        rutasTentativas.sort((r1, r2) -> Double.compare(r1.getCostoTotal(), r2.getCostoTotal()));
        
        RutaTentativaDTO mejorRuta = rutasTentativas.get(0);
        System.out.println("   💡 Mejor opción: $" + String.format("%.2f", mejorRuta.getCostoTotal()) + 
                          " (" + mejorRuta.getTramos().size() + " tramos)");
        System.out.println("   📊 Total de opciones disponibles: " + rutasTentativas.size());
        
        return rutasTentativas;
    }

    /**
     * 🔍 BUSCAR RUTAS EN BD por origen y destino
     * Busca rutas existentes que tengan tramos que coincidan con el origen y destino solicitados
     */
    private List<Ruta> buscarRutasPorOrigenDestino(String origen, String destino) {
        // Obtener todas las rutas y filtrar por origen/destino de tramos
        List<Ruta> todasLasRutas = rutaRepository.findAll();
        List<Ruta> rutasCoincidentes = new ArrayList<>();
        
        for (Ruta ruta : todasLasRutas) {
            if (rutaCoincideConOrigenDestino(ruta, origen, destino)) {
                rutasCoincidentes.add(ruta);
            }
        }
        
        return rutasCoincidentes;
    }

    /**
     * 🎯 VERIFICAR si una ruta coincide con origen y destino
     * Verifica si el primer tramo empieza en el origen y el último termina en el destino
     */
    private boolean rutaCoincideConOrigenDestino(Ruta ruta, String origen, String destino) {
        if (ruta.getTramos() == null || ruta.getTramos().isEmpty()) {
            return false;
        }
        
        // Obtener primer y último tramo
        Tramo primerTramo = ruta.getTramos().get(0);
        Tramo ultimoTramo = ruta.getTramos().get(ruta.getTramos().size() - 1);
        
        // Verificar coincidencias (tolerante a mayúsculas y espacios)
        boolean origenCoincide = coincideUbicacion(primerTramo.getOrigen().getDireccion(), origen);
        boolean destinoCoincide = coincideUbicacion(ultimoTramo.getDestino().getDireccion(), destino);
        
        return origenCoincide && destinoCoincide;
    }

    /**
     * 📍 VERIFICAR coincidencia de ubicaciones
     * Compara direcciones de manera tolerante (ignora mayúsculas, espacios extra, etc.)
     */
    private boolean coincideUbicacion(String direccionBD, String direccionSolicitada) {
        if (direccionBD == null || direccionSolicitada == null) {
            return false;
        }
        
        String bdNormalizada = normalizarDireccion(direccionBD);
        String solicitadaNormalizada = normalizarDireccion(direccionSolicitada);
        
        // Verificar coincidencia exacta o parcial (contiene la ciudad principal)
        return bdNormalizada.contains(solicitadaNormalizada) || 
               solicitadaNormalizada.contains(bdNormalizada);
    }

    /**
     * 📝 NORMALIZAR direcciones para comparación
     */
    private String normalizarDireccion(String direccion) {
        return direccion.toLowerCase()
                       .replaceAll("\\s+", " ")
                       .replaceAll("[,.-]", "")
                       .trim();
    }

    /**
     * 🔄 CONVERTIR Ruta de BD a RutaTentativaDTO
     * Convierte una ruta existente de la BD al formato que espera el frontend
     */
    private RutaTentativaDTO convertirRutaADTO(Ruta ruta) {
        RutaTentativaDTO rutaDTO = new RutaTentativaDTO();
        
        // Generar descripción del tipo de ruta
        String tipoRuta = generarTipoRuta(ruta);
        rutaDTO.setTipo(tipoRuta);
        
        // Convertir tramos (solo los que tengan datos completos)
        List<TramoTentativoDTO> tramosDTO = new ArrayList<>();
        for (Tramo tramo : ruta.getTramos()) {
            try {
                TramoTentativoDTO tramoDTO = convertirTramoADTO(tramo);
                tramosDTO.add(tramoDTO);
            } catch (Exception e) {
                // Si un tramo no tiene datos completos, rechazar toda la ruta
                throw new RuntimeException("Ruta ID " + ruta.getIdRuta() + " tiene tramos incompletos: " + e.getMessage());
            }
        }
        
        if (tramosDTO.isEmpty()) {
            throw new RuntimeException("Ruta ID " + ruta.getIdRuta() + " no tiene tramos válidos");
        }
        
        rutaDTO.setTramos(tramosDTO);
        
        // Calcular costo total y tiempo
        double costoTotal = tramosDTO.stream()
                .mapToDouble(TramoTentativoDTO::getCosto)
                .sum();
        rutaDTO.setCostoTotal(costoTotal);
        
        String tiempoTotal = calcularTiempoTotalEstimado(ruta);
        rutaDTO.setTiempoTotal(tiempoTotal);
        
        return rutaDTO;
    }

    /**
     * 📝 GENERAR descripción del tipo de ruta
     */
    private String generarTipoRuta(Ruta ruta) {
        if (ruta.getCantidadDepositos() == null || ruta.getCantidadDepositos() == 0) {
            return "Ruta Directa";
        } else {
            return "Ruta con " + ruta.getCantidadDepositos() + " depósito(s) - " + 
                   ruta.getCantidadTramos() + " tramos";
        }
    }

    /**
     * 🔄 CONVERTIR Tramo de BD a TramoTentativoDTO
     * Solo procesa tramos que tengan datos completos en BD
     */
    private TramoTentativoDTO convertirTramoADTO(Tramo tramo) throws Exception {
        TramoTentativoDTO tramoDTO = new TramoTentativoDTO();
        
        tramoDTO.setOrigen(tramo.getOrigen().getDireccion());
        tramoDTO.setDestino(tramo.getDestino().getDireccion());
        
        // ✅ VALIDAR que existan datos reales en BD
        if (tramo.getDistanciaEstimada() == null) {
            throw new Exception("Tramo sin distancia estimada en BD: " + 
                              tramo.getOrigen().getDireccion() + " → " + tramo.getDestino().getDireccion());
        }
        
        if (tramo.getCostoAproximado() == null) {
            throw new Exception("Tramo sin costo aproximado en BD: " + 
                              tramo.getOrigen().getDireccion() + " → " + tramo.getDestino().getDireccion());
        }
        
        // 📋 USAR SOLO DATOS REALES DE BD
        tramoDTO.setDistanciaKm(tramo.getDistanciaEstimada());
        tramoDTO.setCosto(tramo.getCostoAproximado());
        
        // Calcular duración estimada basada en distancia real
        String duracion = calcularDuracionEstimada(tramo.getDistanciaEstimada());
        tramoDTO.setDuracion(duracion);
        
        return tramoDTO;
    }

    /**
     * ⏱️ CALCULAR duración estimada basada en distancia
     */
    private String calcularDuracionEstimada(double distanciaKm) {
        // Velocidad promedio: 60 km/h en ruta, considerando paradas
        double horas = distanciaKm / 60.0;
        long horasEnteras = (long) horas;
        long minutos = (long) ((horas - horasEnteras) * 60);
        
        if (horasEnteras > 0) {
            return horasEnteras + "h " + minutos + "m";
        } else {
            return minutos + "m";
        }
    }

    /**
     * ⏱️ CALCULAR tiempo total estimado de la ruta
     */
    private String calcularTiempoTotalEstimado(Ruta ruta) {
        // Siempre calcular distancias con Google Maps en tiempo real
        double distanciaTotal = ruta.getTramos().stream()
                .mapToDouble(this::calcularDistanciaConGoogleMaps)
                .sum();
                
        double horasViaje = distanciaTotal / 80.0;
        
        String horas = String.valueOf(horasViaje);
        
        return horas;
    }

    /**
     * 🗺️ CALCULAR distancia usando Google Maps
     */
    private double calcularDistanciaConGoogleMaps(Tramo tramo) {
        try {
            var distancia = geoService.calcularDistancia(
                    tramo.getOrigen().getDireccion(),
                    tramo.getDestino().getDireccion());
            double km = Double.parseDouble(distancia.getKilometros().replace(" km", "").replace(",", "."));
            System.out.println("🗺️ Distancia calculada con Google Maps: " + 
                             tramo.getOrigen().getDireccion() + " → " + 
                             tramo.getDestino().getDireccion() + ": " + km + " km");
            return km;
        } catch (Exception e) {
            System.err.println("⚠️ Error calculando distancia con Google Maps: " + e.getMessage());
            return 100.0; // Fallback: 100 km por defecto
        }
    }

}
