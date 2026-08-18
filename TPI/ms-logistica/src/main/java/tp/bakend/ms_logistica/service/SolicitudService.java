package tp.bakend.ms_logistica.service;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import tp.bakend.ms_logistica.dto.CalculoTarifaDTO;
import tp.bakend.ms_logistica.dto.CamionDTO;
import tp.bakend.ms_logistica.dto.ClienteDTO;
import tp.bakend.ms_logistica.dto.ContenedorDTO;
import tp.bakend.ms_logistica.dto.NuevaSolicitudDTO;
import tp.bakend.ms_logistica.dto.ruta.RutaAsignacionDTO;
import tp.bakend.ms_logistica.dto.ruta.TramoTentativoDTO;
import tp.bakend.ms_logistica.model.Ruta;
import tp.bakend.ms_logistica.model.Solicitud;
import tp.bakend.ms_logistica.model.Solicitud.EstadoSolicitud;
import tp.bakend.ms_logistica.model.Tramo;
import tp.bakend.ms_logistica.model.Ubicacion;
import tp.bakend.ms_logistica.repository.RutaRepository;
import tp.bakend.ms_logistica.repository.SolicitudRepository;
import tp.bakend.ms_logistica.service.Clients.InventarioRestClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SolicitudService {

    private final SolicitudRepository solicitudRepository;
    private final InventarioRestClient inventarioRestClient;
    private final RutaRepository rutaRepository;
    private final TarifaService tarifaService;

    public SolicitudService(SolicitudRepository solicitudRepository,
                            InventarioRestClient inventarioRestClient,
                            RutaRepository rutaRepository, 
                            TarifaService tarifaService) {
        this.solicitudRepository = solicitudRepository;
        this.inventarioRestClient = inventarioRestClient;
        this.rutaRepository = rutaRepository;
        this.tarifaService = tarifaService;
    }

   public Solicitud crearSolicitudCompleta(NuevaSolicitudDTO dto) {

    // ======================
    // CLIENTE EXISTENTE
    // ======================
    ClienteDTO cliente = inventarioRestClient.obtenerClientePorId(dto.getIdCliente());
    if (cliente == null)
        throw new RuntimeException("Cliente no encontrado con ID " + dto.getIdCliente());

    // ======================
    // CONTENEDOR EXISTENTE
    // ======================
    ContenedorDTO contenedor = inventarioRestClient.obtenerContenedorPorId(dto.getIdContenedor());
    if (contenedor == null)
        throw new RuntimeException("Contenedor no encontrado con ID " + dto.getIdContenedor());

    // ======================
    // SOLICITUD
    // ======================
    Solicitud solicitud = new Solicitud();
    solicitud.setIdCliente(cliente.getIdCliente());
    solicitud.setIdContenedor(contenedor.getIdContenedor());
    solicitud.setOrigen(dto.getOrigen());
    solicitud.setDestino(dto.getDestino());
    solicitud.setFechaCreacion(LocalDateTime.now());
    solicitud.setEstado(dto.getEstado() != null ? dto.getEstado() : EstadoSolicitud.BORRADOR);
    solicitud.setCostoEstimado(null);
    solicitud.setTiempoEstimado(null);

    solicitudRepository.save(solicitud);

    System.out.println("✅ Solicitud registrada correctamente con cliente "
            + cliente.getIdCliente() + " y contenedor " + contenedor.getIdContenedor());

    return solicitud;
}



   @Transactional
public Solicitud asignarRuta(Integer idSolicitud, RutaAsignacionDTO dto) {
    Solicitud solicitud = solicitudRepository.findById(idSolicitud)
            .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));

    Ruta ruta = new Ruta();
    ruta.setSolicitudId(solicitud.getIdSolicitud());
    ruta.setCantidadTramos(dto.getTramos().size());
    ruta.setCantidadDepositos((int) dto.getTramos().stream()
            .filter(t -> t.getDestino().toLowerCase().contains("depósito")).count());

    List<Tramo> tramos = new ArrayList<>();

    for (TramoTentativoDTO tramoDTO : dto.getTramos()) {
        Tramo tramo = new Tramo();
        tramo.setRuta(ruta);
        tramo.setEstadoTramo("ASIGNADO");

        Ubicacion origen = new Ubicacion(tramoDTO.getOrigen(), null, null);
        Ubicacion destino = new Ubicacion(tramoDTO.getDestino(), null, null);

        tramo.setOrigen(origen);
        tramo.setDestino(destino);
        tramos.add(tramo);
    }

    ruta.setTramos(tramos);
    rutaRepository.save(ruta); // 👈 clave: se guarda la ruta directamente

    solicitud.setRuta(ruta);
    solicitud.setEstado(Solicitud.EstadoSolicitud.PROGRAMADA);
    // tiempoEstimado opcional: lo podés calcular luego
    refrescarEstimadoSolicitud(solicitud); // suma costos de tramos y guarda
    solicitudRepository.save(solicitud);

    System.out.println("✅ Ruta creada y asignada correctamente a la solicitud " + idSolicitud);
    return solicitud;
}



/**
 * CÁLCULO COMPLETO DE COSTO DE ENTREGA - VERSIÓN MEJORADA
 * =======================================================
 * 
 * Este método utiliza el TarifaService especializado para calcular el costo completo
 * de una entrega según todos los componentes especificados en el enunciado del TPI:
 * 
 * COMPONENTES DEL CÁLCULO (delegados al TarifaService):
 * 1. Cargos de Gestión: Valor fijo por cantidad de tramos
 * 2. Costo por Kilómetro: Según camión específico o promedio de elegibles
 * 3. Costo de Combustible: Consumo × distancia × precio por litro
 * 4. Estadías en Depósitos: Tiempo real × tarifa diaria específica del depósito
 * 
 * PARÁMETROS:
 * @param idSolicitud ID de la solicitud a calcular
 * @param esReal true = usa fechas reales de tramos, false = usa estimaciones
 * 
 * FLUJO DEL MÉTODO:
 * 1. Validar existencia de solicitud y ruta
 * 2. Obtener datos del contenedor desde ms-inventario
 * 3. Delegar cálculo completo al TarifaService especializado
 * 4. Guardar resultado en solicitud (costoEstimado o costoFinal según parámetro)
 * 5. Actualizar costos individuales de tramos si es necesario
 * 
 * @return Solicitud actualizada con los nuevos costos calculados
 */
@Transactional
public Solicitud calcularCostoEntrega(Integer idSolicitud, boolean esReal) {

    // 1. VALIDACIONES INICIALES
    Solicitud solicitud = solicitudRepository.findById(idSolicitud)
            .orElseThrow(() -> new RuntimeException("Solicitud no encontrada con ID: " + idSolicitud));

    Ruta ruta = rutaRepository.findBySolicitudId(idSolicitud)
            .orElseThrow(() -> new RuntimeException("Ruta no encontrada para la solicitud ID: " + idSolicitud));

    // 2. OBTENER DATOS DEL CONTENEDOR
    ContenedorDTO contenedor = inventarioRestClient.obtenerContenedorPorId(solicitud.getIdContenedor());
    if (contenedor == null) {
        throw new RuntimeException("Contenedor no encontrado en ms-inventario con ID: " + solicitud.getIdContenedor());
    }

    // 3. DELEGAR CÁLCULO COMPLETO AL SERVICIO ESPECIALIZADO
    try {
        System.out.println("🔍 DEBUG: Iniciando cálculo de tarifa para solicitud " + idSolicitud);
        System.out.println("🔍 DEBUG: Ruta encontrada: " + (ruta != null ? "ID " + ruta.getIdRuta() : "NULL"));
        System.out.println("🔍 DEBUG: Contenedor obtenido: " + (contenedor != null ? "ID " + contenedor.getIdContenedor() : "NULL"));
        System.out.println("🔍 DEBUG: Es cálculo real: " + esReal);
        
        if (ruta.getTramos() == null || ruta.getTramos().isEmpty()) {
            System.out.println("⚠️ DEBUG: La ruta no tiene tramos cargados");
        } else {
            System.out.println("🔍 DEBUG: Cantidad de tramos: " + ruta.getTramos().size());
        }
        
        CalculoTarifaDTO resultado = tarifaService.calcularTarifaCompleta(ruta, contenedor, esReal);
        
        // 4. ACTUALIZAR SOLICITUD CON RESULTADOS
        if (esReal) {
            solicitud.setCostoFinal(resultado.getCostoTotal());
            solicitud.setTiempoReal(resultado.getTiempoTotalHoras() != null ? resultado.getTiempoTotalHoras().intValue() : 0);
            System.out.println("✅ Costo FINAL calculado: $" + resultado.getCostoTotal());
        } else {
            solicitud.setCostoEstimado(resultado.getCostoTotal());
            solicitud.setTiempoEstimado(resultado.getTiempoTotalHoras() != null ? resultado.getTiempoTotalHoras().intValue() : 0);
            System.out.println("✅ Costo ESTIMADO calculado: $" + resultado.getCostoTotal());
        }
        
        // 5. MOSTRAR DESGLOSE DETALLADO
        System.out.println("\n📊 DESGLOSE DE COSTOS:");
        System.out.println("   💼 Cargos de Gestión: $" + resultado.getCargosGestion());
        System.out.println("   🛣️  Costos por Kilómetro: $" + resultado.getCostosPorKilometro());
        System.out.println("   ⛽ Costos de Combustible: $" + resultado.getCostosCombustible());
        System.out.println("   🏗️  Estadías en Depósitos: $" + resultado.getCostosEstadias());
        System.out.println("   📏 Kilómetros Totales: " + resultado.getKilometrosTotales() + " km");
        System.out.println("   ⏱️  Tiempo Total: " + resultado.getTiempoTotalHoras() + " horas");
        System.out.println("   💰 TOTAL: $" + resultado.getCostoTotal());
        
        return solicitudRepository.save(solicitud);
        
    } catch (Exception e) {
        System.err.println("❌ DEBUG: Error en cálculo de tarifa para solicitud " + idSolicitud);
        System.err.println("❌ DEBUG: Tipo de excepción: " + e.getClass().getSimpleName());
        System.err.println("❌ DEBUG: Mensaje: " + e.getMessage());
        e.printStackTrace();
        throw new RuntimeException("Error al calcular costo de entrega: " + e.getMessage(), e);
    }
}
    //helpers
    
    /** Recalcula y guarda el costoEstimado de la solicitud sumando tramos.costoAproximado */
    private void refrescarEstimadoSolicitud(Solicitud s) {
        var ruta = s.getRuta();
        if (ruta == null || ruta.getTramos() == null) return;
        double total = ruta.getTramos().stream()
                .mapToDouble(t -> t.getCostoAproximado() != null ? t.getCostoAproximado() : 0.0)
                .sum();
        s.setCostoEstimado(total);
        solicitudRepository.save(s);
    }

    /**
     * CONSULTAR ESTADO DEL CONTENEDOR (REQUERIMIENTO: Cliente)
     * ========================================================
     * Permite a los clientes consultar el estado actual de su contenedor
     * incluyendo información de seguimiento básica según el enunciado.
     */
    public Map<String, Object> consultarEstadoContenedor(Integer idSolicitud) {
        Solicitud solicitud = solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));

        ContenedorDTO contenedor = inventarioRestClient.obtenerContenedorPorId(solicitud.getIdContenedor());
        ClienteDTO cliente = inventarioRestClient.obtenerClientePorId(solicitud.getIdCliente());

        Map<String, Object> estado = new HashMap<>();
        estado.put("idSolicitud", solicitud.getIdSolicitud());
        estado.put("estadoSolicitud", solicitud.getEstado().toString());
        estado.put("contenedor", contenedor);
        estado.put("cliente", cliente.getNombre());
        estado.put("origen", solicitud.getOrigen().getDireccion());
        estado.put("destino", solicitud.getDestino().getDireccion());
        estado.put("costoEstimado", solicitud.getCostoEstimado());
        estado.put("tiempoEstimado", solicitud.getTiempoEstimado());
        estado.put("fechaCreacion", solicitud.getFechaCreacion());

        // Agregar información de tramos si existe ruta
        if (solicitud.getRuta() != null && solicitud.getRuta().getTramos() != null) {
            List<Map<String, Object>> tramosInfo = new ArrayList<>();
            for (Tramo tramo : solicitud.getRuta().getTramos()) {
                Map<String, Object> tramoInfo = new HashMap<>();
                tramoInfo.put("origen", tramo.getOrigen().getDireccion());
                tramoInfo.put("destino", tramo.getDestino().getDireccion());
                tramoInfo.put("estado", tramo.getEstadoTramo());
                tramoInfo.put("fechaInicio", tramo.getFechaHoraInicio());
                tramoInfo.put("fechaFin", tramo.getFechaHoraFin());
                if (tramo.getIdCamion() != null) {
                    CamionDTO camion = inventarioRestClient.obtenerCamionPorId(tramo.getIdCamion());
                    tramoInfo.put("camion", camion != null ? camion.getDominio() : "No asignado");
                }
                tramosInfo.add(tramoInfo);
            }
            estado.put("tramos", tramosInfo);
        }

        return estado;
    }

    /**
     * CONSULTAR CONTENEDORES PENDIENTES (REQUERIMIENTO: Operador/Administrador)
     * =========================================================================
     * Permite consultar contenedores pendientes con filtros según el enunciado.
     */
    public List<Map<String, Object>> consultarContenedoresPendientes(String estadoFiltro, Integer idClienteFiltro) {
        List<Solicitud> solicitudes = solicitudRepository.findAll();

        // Aplicar filtros simples
        var solicitudesFiltradas = solicitudes.stream()
                .filter(s -> estadoFiltro == null || s.getEstado().toString().equalsIgnoreCase(estadoFiltro))
                .filter(s -> idClienteFiltro == null || s.getIdCliente().equals(idClienteFiltro))
                .filter(s -> !s.getEstado().equals(EstadoSolicitud.ENTREGADA)) // Solo pendientes
                .toList();

        List<Map<String, Object>> resultado = new ArrayList<>();
        for (Solicitud solicitud : solicitudesFiltradas) {
            ContenedorDTO contenedor = inventarioRestClient.obtenerContenedorPorId(solicitud.getIdContenedor());
            ClienteDTO cliente = inventarioRestClient.obtenerClientePorId(solicitud.getIdCliente());

            Map<String, Object> item = new HashMap<>();
            item.put("idSolicitud", solicitud.getIdSolicitud());
            item.put("estadoSolicitud", solicitud.getEstado().toString());
            item.put("contenedor", contenedor);
            item.put("cliente", cliente.getNombre());
            item.put("origen", solicitud.getOrigen().getDireccion());
            item.put("destino", solicitud.getDestino().getDireccion());
            item.put("costoEstimado", solicitud.getCostoEstimado());
            item.put("fechaCreacion", solicitud.getFechaCreacion());

            // Ubicación actual (último tramo)
            if (solicitud.getRuta() != null && solicitud.getRuta().getTramos() != null) {
                var tramos = solicitud.getRuta().getTramos();
                if (!tramos.isEmpty()) {
                    Tramo ultimoTramo = tramos.get(tramos.size() - 1);
                    String ubicacionActual = "FINALIZADO".equals(ultimoTramo.getEstadoTramo()) ? 
                            ultimoTramo.getDestino().getDireccion() : ultimoTramo.getOrigen().getDireccion();
                    item.put("ubicacionActual", ubicacionActual);
                }
            }

            resultado.add(item);
        }

        return resultado;
    }


}