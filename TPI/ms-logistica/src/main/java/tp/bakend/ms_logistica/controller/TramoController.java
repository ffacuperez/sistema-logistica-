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
import org.springframework.web.bind.annotation.RestController;

import tp.bakend.ms_logistica.dto.TramoResumenDTO;
import tp.bakend.ms_logistica.dto.tramo.TramoCamionAsignacionDTO;
import tp.bakend.ms_logistica.model.Tramo;
import tp.bakend.ms_logistica.repository.TramoRepository;
import tp.bakend.ms_logistica.service.TramoService;

@RestController
@RequestMapping("/tramos")
public class TramoController {

    private final TramoRepository tramoRepository;
    private final TramoService tramoService;

    public TramoController(TramoRepository tramoRepository,TramoService tramoService) {
        this.tramoRepository = tramoRepository;
        this.tramoService = tramoService;
    }

    // ====== LECTURAS (CLIENTE o ADMIN) ======
    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @GetMapping
    public List<Tramo> getAll() {
        return tramoRepository.findAll();
    }

    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @GetMapping("/{id}")
    public Tramo getById(@PathVariable Integer id) {
        return tramoRepository.findById(id).orElse(null);
    }

    // ====== ALTAS / CAMBIOS (solo ADMIN) ======
    @PreAuthorize("hasAnyRole('ADMIN', 'TRANSPORTISTA')")
    @PostMapping
    public Tramo create(@RequestBody Tramo tramo) {
        return tramoRepository.save(tramo);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TRANSPORTISTA')")
    @PutMapping("/{id}")
    public Tramo update(@PathVariable Integer id, @RequestBody Tramo tramo) {
        tramo.setIdTramo(id);
        return tramoRepository.save(tramo);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TRANSPORTISTA')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        tramoRepository.deleteById(id);
    }

    // ====== ASIGNACIÓN DE CAMIÓN (solo ADMIN) ======
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{idTramo}/asignar-camion")
    public String asignarCamion(
            @PathVariable Integer idTramo,
            @RequestBody TramoCamionAsignacionDTO dto) {
        tramoService.asignarCamion(idTramo, dto);
        return "✅ Camión asignado correctamente al tramo " + idTramo;
    }

    // ====== OPERACIONES DEL TRANSPORTISTA ======
    @PreAuthorize("hasAnyRole('TRANSPORTISTA','ADMIN')")
    @PutMapping("/{id}/iniciar")
    public Tramo iniciarTramo(@PathVariable Integer id) {
        return tramoService.iniciarTramo(id);
    }

    @PreAuthorize("hasAnyRole('TRANSPORTISTA','ADMIN')")
    @PutMapping("/{id}/finalizar")
    public Tramo finalizarTramo(@PathVariable Integer id) {
        return tramoService.finalizarTramo(id);
    }

    @PreAuthorize("hasAnyRole('TRANSPORTISTA','ADMIN')")
    @GetMapping("/transportista/{nombre}")
    public List<TramoResumenDTO> obtenerTramosPorTransportista(@PathVariable String nombre) {
        return tramoService.obtenerTramosPorTransportista(nombre);
    }

    @PreAuthorize("hasRole('TRANSPORTISTA')")
    @GetMapping("/mis-asignados")
    public List<TramoResumenDTO> obtenerMisTramos() {
        // Por ahora retornamos todos los tramos, idealmente debería usar el JWT para obtener el nombre del transportista
        return tramoService.obtenerTramosPorTransportista("transportista");
    }

    // ====== CONSULTAS DE CAMIONES (ADMIN) ======
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/camiones/disponibles")
    public List<Map<String, Object>> obtenerCamionesDisponibles() {
        return tramoService.obtenerEstadoCamiones(true);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/camiones/ocupados")
    public List<Map<String, Object>> obtenerCamionesOcupados() {
        return tramoService.obtenerEstadoCamiones(false);
    }
}
