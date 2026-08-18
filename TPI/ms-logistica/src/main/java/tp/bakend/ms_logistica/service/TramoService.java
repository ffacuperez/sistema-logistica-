package tp.bakend.ms_logistica.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tp.bakend.ms_logistica.dto.CamionDTO;
import tp.bakend.ms_logistica.dto.ContenedorDTO;
import tp.bakend.ms_logistica.dto.TramoResumenDTO;
import tp.bakend.ms_logistica.dto.tramo.TramoCamionAsignacionDTO;
import tp.bakend.ms_logistica.model.Solicitud;
import tp.bakend.ms_logistica.model.Tramo;
import tp.bakend.ms_logistica.repository.SolicitudRepository;
import tp.bakend.ms_logistica.repository.TarifaRepository;
import tp.bakend.ms_logistica.repository.TramoRepository;
import tp.bakend.ms_logistica.service.Clients.InventarioRestClient;
import tp.bakend.ms_logistica.service.maps.GeoService;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TramoService {

    private final TramoRepository tramoRepository;
    private final SolicitudRepository solicitudRepository;
    private final InventarioRestClient inventarioRestClient;
    private final TarifaRepository tarifaRepository;
    private final GeoService geoService;

    // ======================
    // 1️⃣ ASIGNAR CAMIÓN
    // ======================
    @Transactional
    public Tramo asignarCamion(Integer idTramo, TramoCamionAsignacionDTO dto) {
        System.out.println("➡️ Asignando camión " + dto.getIdCamion() + " al tramo " + idTramo);

        Tramo tramo = tramoRepository.findById(idTramo)
                .orElseThrow(() -> new RuntimeException("Tramo no encontrado"));

        CamionDTO camion = inventarioRestClient.obtenerCamionPorId(dto.getIdCamion());
        if (camion == null)
            throw new RuntimeException("Camión no encontrado en ms-inventario");

        if (camion.getDisponible() == null || !camion.getDisponible())
            throw new RuntimeException("Camión no disponible actualmente");

        // 🔹 Validar capacidades del contenedor
        Solicitud solicitud = solicitudRepository.findById(tramo.getRuta().getSolicitudId())
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));
        ContenedorDTO contenedor = inventarioRestClient.obtenerContenedorPorId(solicitud.getIdContenedor());
        if (contenedor == null)
            throw new RuntimeException("Contenedor no encontrado en ms-inventario");

        if (contenedor.getPeso() > camion.getCapacidadPeso())
            throw new RuntimeException("❌ El peso del contenedor excede la capacidad máxima del camión");

        if (contenedor.getVolumen() > camion.getCapacidadVolumen())
            throw new RuntimeException("❌ El volumen del contenedor excede la capacidad máxima del camión");

        // 🔹 Calcular costo estimado del tramo
        double km = calcularDistancia(tramo);
        double costoTramo = calcularCostoTramo(km, camion);
        tramo.setCostoAproximado(costoTramo);

        tramo.setIdCamion(dto.getIdCamion());
        tramo.setEstadoTramo("PROGRAMADO");

        // 🔹 Guardar tramo actualizado
        Tramo actualizado = tramoRepository.save(tramo);

        // 🔹 Marcar camión como ocupado
        inventarioRestClient.actualizarDisponibilidadCamion(dto.getIdCamion(), false);

        System.out.println("🚚 Camión " + dto.getIdCamion() + " asignado con costo estimado $" + costoTramo);
        return actualizado;
    }

    // ======================
    // 2️⃣ INICIAR TRAMO
    // ======================
    @Transactional
    public Tramo iniciarTramo(Integer idTramo) {
        Tramo tramo = tramoRepository.findById(idTramo)
                .orElseThrow(() -> new RuntimeException("Tramo no encontrado"));

        if (!"PROGRAMADO".equals(tramo.getEstadoTramo()))
            throw new RuntimeException("El tramo no está programado o ya fue iniciado");

        tramo.setEstadoTramo("EN_TRANSITO");
        tramo.setFechaHoraInicio(LocalDateTime.now());
        System.out.println("🚛 Tramo " + idTramo + " iniciado a las " + tramo.getFechaHoraInicio());
        return tramoRepository.save(tramo);
    }

    // ======================
    // 3️⃣ FINALIZAR TRAMO
    // ======================
    @Transactional
    public Tramo finalizarTramo(Integer idTramo) {
        Tramo tramo = tramoRepository.findById(idTramo)
                .orElseThrow(() -> new RuntimeException("Tramo no encontrado"));

        if (!"EN_TRANSITO".equals(tramo.getEstadoTramo()))
            throw new RuntimeException("El tramo no está en tránsito o ya fue finalizado");

        tramo.setEstadoTramo("FINALIZADO");
        tramo.setFechaHoraFin(LocalDateTime.now());

        if (tramo.getFechaHoraInicio() != null) {
            long horas = Duration.between(tramo.getFechaHoraInicio(), tramo.getFechaHoraFin()).toHours();
            System.out.println("⏱️ Duración real del tramo " + idTramo + ": " + horas + " horas");
        }

        Tramo finalizado = tramoRepository.save(tramo);

        // 🔹 Liberar camión
        if (tramo.getIdCamion() != null) {
            inventarioRestClient.actualizarDisponibilidadCamion(tramo.getIdCamion(), true);
            System.out.println("✅ Camión " + tramo.getIdCamion() + " liberado.");
        }

        return finalizado;
    }

    // ======================
    // 4️⃣ CONSULTAR TRAMOS POR TRANSPORTISTA
    // ======================
    @Transactional
    public List<TramoResumenDTO> obtenerTramosPorTransportista(String nombre) {
        var tramos = tramoRepository.findAll()
                .stream()
                .filter(t -> {
                    var camion = inventarioRestClient.obtenerCamionPorId(t.getIdCamion());
                    return camion != null && nombre.equalsIgnoreCase(camion.getNombreTransportista());
                })
                .toList();

        return tramos.stream().map(t -> {
            TramoResumenDTO dto = new TramoResumenDTO();
            dto.setIdTramo(t.getIdTramo());
            dto.setOrigen(t.getOrigen().getDireccion());
            dto.setDestino(t.getDestino().getDireccion());
            dto.setEstadoTramo(t.getEstadoTramo());
            dto.setCostoAproximado(t.getCostoAproximado() != null ? t.getCostoAproximado() : 0.0);
            dto.setFechaHoraInicio(t.getFechaHoraInicio());
            dto.setFechaHoraFin(t.getFechaHoraFin());
            return dto;
        }).toList();
    }

    // ======================
    // 🔧 HELPERS
    // ======================
    private double calcularDistancia(Tramo tramo) {
        try {
            var distancia = geoService.calcularDistancia(
                    tramo.getOrigen().getDireccion(),
                    tramo.getDestino().getDireccion());
            return Double.parseDouble(distancia.getKilometros().replace(" km", ""));
        } catch (Exception e) {
            System.out.println("⚠️ No se pudo calcular la distancia: " + e.getMessage());
            return 0.0;
        }
    }

    private double calcularCostoTramo(double km, CamionDTO camion) {
        double costoBaseKm = obtenerTarifa("Costo base por km", 500.0);
        double costoCombustibleLitro = obtenerTarifa("Combustible por litro", 1000.0);

        double costoCamionKm = camion.getCostoKm();
        double consumo = camion.getConsumoCombustible();
        
        double total = km * (costoBaseKm + (consumo * costoCombustibleLitro) + costoCamionKm);
        return total;
    }

    private double obtenerTarifa(String descripcion, double defecto) {
        var tarifa = tarifaRepository.findByDescripcion(descripcion);
        return tarifa != null ? tarifa.getValor() : defecto;
    }

    /**
     * CONSULTAR ESTADO DE CAMIONES (REQUERIMIENTO: Operador/Administrador)
     * ====================================================================
     * Permite observar qué camiones están libres u ocupados según el enunciado.
     */
    public List<Map<String, Object>> obtenerEstadoCamiones(boolean disponibles) {
        List<CamionDTO> todosCamiones = inventarioRestClient.obtenerCamionesDisponibles();
        
        return todosCamiones.stream()
                .filter(camion -> disponibles ? 
                    (camion.getDisponible() != null && camion.getDisponible()) : 
                    (camion.getDisponible() == null || !camion.getDisponible()))
                .map(camion -> {
                    Map<String, Object> info = new HashMap<>();
                    info.put("idCamion", camion.getIdCamion());
                    info.put("dominio", camion.getDominio());
                    info.put("transportista", camion.getNombreTransportista());
                    info.put("capacidadPeso", camion.getCapacidadPeso());
                    info.put("capacidadVolumen", camion.getCapacidadVolumen());
                    info.put("disponible", camion.getDisponible());
                    
                    // Si está ocupado, buscar en qué tramo está
                    if (!disponibles && camion.getDisponible() != null && !camion.getDisponible()) {
                        var tramoActual = tramoRepository.findAll().stream()
                                .filter(t -> camion.getIdCamion().equals(t.getIdCamion()))
                                .filter(t -> "EN_TRANSITO".equals(t.getEstadoTramo()) || "PROGRAMADO".equals(t.getEstadoTramo()))
                                .findFirst();
                        
                        if (tramoActual.isPresent()) {
                            info.put("tramoActual", tramoActual.get().getIdTramo());
                            info.put("origen", tramoActual.get().getOrigen().getDireccion());
                            info.put("destino", tramoActual.get().getDestino().getDireccion());
                        }
                    }
                    
                    return info;
                })
                .toList();
    }
}
