package tp.bakend.ms_logistica.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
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

import tp.bakend.ms_logistica.dto.TramoFinalizacionDTO;
import tp.bakend.ms_logistica.dto.ruta.RutaAsignacionDTO;
import tp.bakend.ms_logistica.dto.ruta.RutaTentativaDTO;
import tp.bakend.ms_logistica.model.Ruta;
import tp.bakend.ms_logistica.model.Tramo;
import tp.bakend.ms_logistica.repository.RutaRepository;
import tp.bakend.ms_logistica.repository.TramoRepository;
import tp.bakend.ms_logistica.service.RutaTentativaService;
import tp.bakend.ms_logistica.service.SolicitudService;

@RestController
@RequestMapping("/rutas")
public class RutaController {

    private final RutaRepository rutaRepository;
    private final TramoRepository tramoRepository;
    private final RutaTentativaService rutaTentativaService;
    private final SolicitudService solicitudService;

    public RutaController(RutaRepository rutaRepository, TramoRepository tramoRepository, 
                         RutaTentativaService rutaTentativaService, SolicitudService solicitudService) {
        this.rutaRepository = rutaRepository;
        this.tramoRepository = tramoRepository;
        this.rutaTentativaService = rutaTentativaService;
        this.solicitudService = solicitudService;
    }

    // ====== LECTURAS (CLIENTE o ADMIN) ======
    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @GetMapping
    public List<Ruta> getAll() {
        return rutaRepository.findAll();
    }

    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @GetMapping("/{id}")
    public Ruta getById(@PathVariable Integer id) {
        return rutaRepository.findById(id).orElse(null);
    }

    // ====== ALTAS / CAMBIOS (solo ADMIN) ======
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Ruta create(@RequestBody Ruta ruta) {
        return rutaRepository.save(ruta);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Ruta update(@PathVariable Integer id, @RequestBody Ruta ruta) {
        ruta.setIdRuta(id);
        return rutaRepository.save(ruta);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        rutaRepository.deleteById(id);
    }

    // ====== RUTAS TENTATIVAS (CLIENTE o ADMIN) ======
    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @GetMapping("/tentativas")
    public List<RutaTentativaDTO> obtenerRutasTentativas(
            @RequestParam String origen,
            @RequestParam String destino) throws Exception {
        return rutaTentativaService.calcularRutasTentativas(origen, destino);
    }

    // 🔹 Crear y asignar una ruta a una solicitud (solo ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/asignar/{idSolicitud}")
        public ResponseEntity<String> asignarRuta(@PathVariable Integer idSolicitud, @RequestBody RutaAsignacionDTO dto) {
            solicitudService.asignarRuta(idSolicitud, dto);
            return ResponseEntity.ok("✅ Ruta asignada correctamente a la solicitud " + idSolicitud);
        }


    /**
     * Permite a un transportista finalizar un tramo registrando datos reales
     */
    @PreAuthorize("hasAnyRole('TRANSPORTISTA', 'ADMIN')")
    @PostMapping("/tramos/{tramoId}/finalizar")
    public ResponseEntity<String> finalizarTramo(
            @PathVariable Integer tramoId,
            @RequestBody TramoFinalizacionDTO finalizacionDTO) {
        
        try {
            Tramo tramo = tramoRepository.findById(tramoId)
                .orElseThrow(() -> new RuntimeException("Tramo no encontrado"));
            
            // ✅ Registrar finalización del tramo
            tramo.setFechaHoraFin(finalizacionDTO.getFechaHoraFin());
            tramo.setEstadoTramo("FINALIZADO");
            
            // 💾 Guardar cambios
            tramoRepository.save(tramo);
            
            return ResponseEntity.ok("✅ Tramo finalizado correctamente. Distancia del tramo: " + 
                                   (tramo.getDistanciaEstimada() != null ? tramo.getDistanciaEstimada() + "km" : "por calcular"));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Error al finalizar tramo: " + e.getMessage());
        }
    }

    /**
     * Permite a un transportista iniciar un tramo
     */
    @PreAuthorize("hasAnyRole('TRANSPORTISTA', 'ADMIN')")
    @PostMapping("/tramos/{tramoId}/iniciar")
    public ResponseEntity<String> iniciarTramo(@PathVariable Integer tramoId) {
        try {
            Tramo tramo = tramoRepository.findById(tramoId)
                .orElseThrow(() -> new RuntimeException("Tramo no encontrado"));
            
            tramo.setFechaHoraInicio(java.time.LocalDateTime.now());
            tramo.setEstadoTramo("EN_CURSO");
            
            tramoRepository.save(tramo);
            
            return ResponseEntity.ok("✅ Tramo iniciado correctamente");
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Error al iniciar tramo: " + e.getMessage());
        }
    }

    /**
     * Consultar tramos asignados a un transportista (por ID de camión)
     */
    @PreAuthorize("hasAnyRole('TRANSPORTISTA', 'ADMIN')")
    @GetMapping("/tramos/camion/{idCamion}")
    public ResponseEntity<List<Tramo>> obtenerTramosPorCamion(@PathVariable Integer idCamion) {
        try {
            List<Tramo> tramos = tramoRepository.findByIdCamion(idCamion);
            return ResponseEntity.ok(tramos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Consultar tramos por estado
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENTE')")
    @GetMapping("/tramos/estado/{estado}")
    public ResponseEntity<List<Tramo>> obtenerTramosPorEstado(@PathVariable String estado) {
        try {
            List<Tramo> tramos = tramoRepository.findByEstadoTramo(estado);
            return ResponseEntity.ok(tramos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

