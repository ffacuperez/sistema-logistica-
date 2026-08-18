package tp.bakend.ms_logistica.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tp.bakend.ms_logistica.dto.CalculoTarifaDTO;
import tp.bakend.ms_logistica.dto.ContenedorDTO;
import tp.bakend.ms_logistica.dto.DesempenoRutaDTO;
import tp.bakend.ms_logistica.dto.EstadoRutaHistorialDTO;
import tp.bakend.ms_logistica.dto.EstadisticasRutasDTO;
import tp.bakend.ms_logistica.model.Ruta;
import tp.bakend.ms_logistica.model.Solicitud;
import tp.bakend.ms_logistica.model.Tramo;
import tp.bakend.ms_logistica.repository.RutaRepository;
import tp.bakend.ms_logistica.repository.SolicitudRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RutaService {

    private final RutaRepository rutaRepository;
    private final SolicitudRepository solicitudRepository;
    private final TarifaService tarifaService;

    /**
     * REGLAS DE NEGOCIO: Gestión de rutas reales según requerimientos del TPI
     * - Crear rutas confirmadas a partir de tentativas
     * - Calcular tarifas reales vs estimadas
     * - Gestionar estados y seguimiento de envíos
     * - Registrar fechas estimadas y reales para desempeño
     */

    /**
     * Crea una nueva ruta confirmada
     */
    public Ruta crearRuta(Ruta ruta) {
        // Calcular cantidad de tramos si no está especificada
        if (ruta.getCantidadTramos() == null && ruta.getTramos() != null) {
            ruta.setCantidadTramos(ruta.getTramos().size());
        }
        return rutaRepository.save(ruta);
    }

    /**
     * Obtiene una ruta por ID
     */
    public Optional<Ruta> obtenerRutaPorId(Integer id) {
        return rutaRepository.findById(id);
    }

    /**
     * Obtiene todas las rutas
     */
    public List<Ruta> obtenerTodasLasRutas() {
        return rutaRepository.findAll();
    }

    /**
     * REGLA: "La tarifa final del envío se calcula como..."
     * Calcula la tarifa estimada de una ruta (sin camiones asignados)
     */
    public CalculoTarifaDTO calcularTarifaEstimada(Ruta ruta, ContenedorDTO contenedor) {
        return tarifaService.calcularTarifaCompleta(ruta, contenedor, false);
    }

    /**
     * REGLA: "La tarifa final del envío se calcula como..."
     * Calcula la tarifa real de una ruta (con camiones asignados y fechas reales)
     */
    public CalculoTarifaDTO calcularTarifaReal(Ruta ruta, ContenedorDTO contenedor) {
        return tarifaService.calcularTarifaCompleta(ruta, contenedor, true);
    }

    /**
     * REGLA: "El seguimiento debe mostrar los estados del envío en orden cronológico"
     * Obtiene el estado actual de una ruta basado en sus tramos
     */
    public String obtenerEstadoRuta(Integer idRuta) {
        Optional<Ruta> rutaOpt = rutaRepository.findById(idRuta);
        if (rutaOpt.isEmpty()) {
            return "RUTA_NO_ENCONTRADA";
        }

        return calcularEstadoRuta(rutaOpt.get());
    }

    /**
     * REGLA: "Los tramos de ruta deben registrar fechas estimadas y reales para calcular el desempeño"
     * Calcula el desempeño de una ruta basado en tramos completados
     * TODO: Agregar fechas estimadas al modelo Tramo para comparación completa
     */
    public DesempenoRutaDTO calcularDesempenoRuta(Integer idRuta) {
        Optional<Ruta> rutaOpt = rutaRepository.findById(idRuta);
        if (rutaOpt.isEmpty()) {
            throw new RuntimeException("Ruta no encontrada: " + idRuta);
        }

        Ruta ruta = rutaOpt.get();
        DesempenoRutaDTO desempeno = new DesempenoRutaDTO();
        desempeno.setIdRuta(idRuta);

        int tramosCompletados = 0;
        int tramosEnProgreso = 0;

        for (Tramo tramo : ruta.getTramos()) {
            if (tramo.getFechaHoraFin() != null) {
                tramosCompletados++;
            } else if (tramo.getFechaHoraInicio() != null) {
                tramosEnProgreso++;
            }
        }

        desempeno.setTramosCompletados(tramosCompletados);
        desempeno.setTramosTotales(ruta.getTramos().size());
        desempeno.setTramosEnProgreso(tramosEnProgreso);
        desempeno.setPorcentajeCompletado(
            ruta.getTramos().size() > 0 ? (double) tramosCompletados / ruta.getTramos().size() * 100 : 0
        );

        return desempeno;
    }

    /**
     * Actualiza el estado de un tramo (inicio/fin de viaje)
     * DELEGADA AL TRAMOSERVICE - Esta funcionalidad pertenece allí
     */
    public void actualizarEstadoTramo(Integer idTramo, LocalDateTime fechaHora, String tipo) {
        // Esta funcionalidad está implementada en TramoService:
        // - tramoService.iniciarTramo(idTramo) para tipo "INICIO"
        // - tramoService.finalizarTramo(idTramo) para tipo "FIN"
        throw new UnsupportedOperationException(
            "Use TramoService.iniciarTramo() o TramoService.finalizarTramo() según corresponda. " +
            "Esta funcionalidad fue movida al servicio correcto por separación de responsabilidades."
        );
    }

    /**
     * Obtiene rutas por estado calculado dinámicamente
     * REGLA: "El seguimiento debe mostrar los estados del envío en orden cronológico"
     */
    public List<Ruta> obtenerRutasPorEstado(String estado) {
        List<Ruta> todasLasRutas = rutaRepository.findAll();
        
        return todasLasRutas.stream()
            .filter(ruta -> {
                String estadoActual = calcularEstadoRuta(ruta);
                return estado.equalsIgnoreCase(estadoActual);
            })
            .toList();
    }

    /**
     * Calcula el estado de una ruta basado en sus tramos (método auxiliar)
     */
    private String calcularEstadoRuta(Ruta ruta) {
        List<Tramo> tramos = ruta.getTramos();
        
        if (tramos == null || tramos.isEmpty()) {
            return "PENDIENTE";
        }

        // Verificar si todos los tramos están completados
        boolean todosCompletados = tramos.stream()
            .allMatch(t -> t.getFechaHoraFin() != null);
        
        if (todosCompletados) {
            return "COMPLETADA";
        }

        // Verificar si algún tramo está en progreso
        boolean algunoEnProgreso = tramos.stream()
            .anyMatch(t -> t.getFechaHoraInicio() != null && t.getFechaHoraFin() == null);
        
        if (algunoEnProgreso) {
            return "EN_TRANSITO";
        }

        // Verificar si algún tramo tiene camión asignado
        boolean algunoProgromado = tramos.stream()
            .anyMatch(t -> t.getIdCamion() != null && t.getFechaHoraInicio() == null);
        
        if (algunoProgromado) {
            return "PROGRAMADA";
        }

        return "PENDIENTE";
    }

    /**
     * Obtiene el historial de estados de una ruta (para seguimiento cronológico)
     * REGLA: "El seguimiento debe mostrar los estados del envío en orden cronológico"
     */
    public List<EstadoRutaHistorialDTO> obtenerHistorialEstados(Integer idRuta) {
        Optional<Ruta> rutaOpt = rutaRepository.findById(idRuta);
        if (rutaOpt.isEmpty()) {
            throw new RuntimeException("Ruta no encontrada: " + idRuta);
        }

        Ruta ruta = rutaOpt.get();
        List<EstadoRutaHistorialDTO> historial = new java.util.ArrayList<>();

        // Agregar estado inicial (buscar solicitud por ID)
        Solicitud solicitud = solicitudRepository.findById(ruta.getSolicitudId()).orElse(null);
        LocalDateTime fechaCreacion = solicitud != null ? solicitud.getFechaCreacion() : LocalDateTime.now();
        historial.add(new EstadoRutaHistorialDTO("CREADA", fechaCreacion, "Ruta creada desde solicitud"));

        // Procesar cada tramo para generar historial
        for (Tramo tramo : ruta.getTramos()) {
            if (tramo.getIdCamion() != null) {
                historial.add(new EstadoRutaHistorialDTO("PROGRAMADA", null, "Camión asignado al tramo " + tramo.getIdTramo()));
            }
            
            if (tramo.getFechaHoraInicio() != null) {
                historial.add(new EstadoRutaHistorialDTO("EN_TRANSITO", tramo.getFechaHoraInicio(), "Tramo " + tramo.getIdTramo() + " iniciado"));
            }
            
            if (tramo.getFechaHoraFin() != null) {
                historial.add(new EstadoRutaHistorialDTO("TRAMO_COMPLETADO", tramo.getFechaHoraFin(), "Tramo " + tramo.getIdTramo() + " finalizado"));
            }
        }

        // Agregar estado final si está completada
        boolean todosCompletados = ruta.getTramos().stream()
            .allMatch(t -> t.getFechaHoraFin() != null);
        
        if (todosCompletados && !ruta.getTramos().isEmpty()) {
            LocalDateTime fechaFinal = ruta.getTramos().stream()
                .map(Tramo::getFechaHoraFin)
                .filter(java.util.Objects::nonNull)
                .max(LocalDateTime::compareTo)
                .orElse(null);
            
            historial.add(new EstadoRutaHistorialDTO("COMPLETADA", fechaFinal, "Ruta completada - todos los tramos finalizados"));
        }

        // Ordenar cronológicamente
        historial.sort((a, b) -> {
            if (a.getFechaEstado() == null) return -1;
            if (b.getFechaEstado() == null) return 1;
            return a.getFechaEstado().compareTo(b.getFechaEstado());
        });        return historial;
    }

    /**
     * Obtiene estadísticas generales de rutas
     */
    public EstadisticasRutasDTO obtenerEstadisticas() {
        List<Ruta> todasLasRutas = rutaRepository.findAll();
        
        EstadisticasRutasDTO stats = new EstadisticasRutasDTO();
        stats.setTotalRutas(todasLasRutas.size());
        
        // Contar por estado
        java.util.Map<String, Long> porEstado = todasLasRutas.stream()
            .collect(java.util.stream.Collectors.groupingBy(
                this::calcularEstadoRuta,
                java.util.stream.Collectors.counting()
            ));
        
        stats.setPendientes(porEstado.getOrDefault("PENDIENTE", 0L).intValue());
        stats.setProgramadas(porEstado.getOrDefault("PROGRAMADA", 0L).intValue());
        stats.setEnTransito(porEstado.getOrDefault("EN_TRANSITO", 0L).intValue());
        stats.setCompletadas(porEstado.getOrDefault("COMPLETADA", 0L).intValue());
        
        return stats;
    }

}
