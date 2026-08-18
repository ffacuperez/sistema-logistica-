package tp.bakend.ms_logistica.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import tp.bakend.ms_logistica.dto.NuevaSolicitudDTO;
import tp.bakend.ms_logistica.model.Solicitud;
import tp.bakend.ms_logistica.repository.SolicitudRepository;
import tp.bakend.ms_logistica.service.SolicitudService;

@RestController
@RequestMapping("/solicitudes")
public class SolicitudController {

    private final SolicitudRepository solicitudRepository;
    private final SolicitudService solicitudService;

    public SolicitudController(SolicitudRepository solicitudRepository, SolicitudService solicitudService) {
        this.solicitudRepository = solicitudRepository;
        this.solicitudService = solicitudService;
    }

    // ====== LECTURAS (CLIENTE o ADMIN) ======
    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @GetMapping
    public List<Solicitud> getAll() {
        return solicitudRepository.findAll();
    }

    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @GetMapping("/{id}")
    public Solicitud getById(@PathVariable Integer id) {
        return solicitudRepository.findById(id).orElse(null);
    }

    // ====== ALTAS / CAMBIOS (solo ADMIN) ======
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Solicitud create(@RequestBody NuevaSolicitudDTO nuevaSolicitud) {
        return solicitudService.crearSolicitudCompleta(nuevaSolicitud);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Solicitud update(@PathVariable Integer id, @RequestBody Solicitud solicitud) {
        solicitud.setIdSolicitud(id);
        return solicitudRepository.save(solicitud);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        solicitudRepository.deleteById(id);
    }

    // ====== CÁLCULOS ======
    // Estimado: lectura/consulta -> CLIENTE o ADMIN
    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @GetMapping("/{id}/costo-estimado")
    public Solicitud calcularCostoEstimado(@PathVariable Integer id) {
        return solicitudService.calcularCostoEntrega(id, false);
    }

    // Real: normalmente escribe/afecta estado/costos -> solo ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/costo-real")
    public Solicitud calcularCostoReal(@PathVariable Integer id) {
        return solicitudService.calcularCostoEntrega(id, true);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/asignar-ruta")
    public Solicitud asignarRuta(@PathVariable Integer id, @RequestBody tp.bakend.ms_logistica.dto.ruta.RutaAsignacionDTO rutaAsignacion) {
        return solicitudService.asignarRuta(id, rutaAsignacion);
    }

    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @GetMapping("/{id}/estado")
    public Map<String, Object> consultarEstadoContenedor(@PathVariable Integer id) {
        return solicitudService.consultarEstadoContenedor(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @GetMapping("/pendientes")
    public List<Map<String, Object>> consultarContenedoresPendientes(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Integer idCliente) {
        return solicitudService.consultarContenedoresPendientes(estado, idCliente);
    }
}
