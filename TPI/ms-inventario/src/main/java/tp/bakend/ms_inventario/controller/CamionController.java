package tp.bakend.ms_inventario.controller;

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

import tp.bakend.ms_inventario.model.Camion;
import tp.bakend.ms_inventario.repository.CamionRepository;

@RestController
@RequestMapping("/camiones")
public class CamionController {

    private final CamionRepository repo;

    public CamionController(CamionRepository repo) {
        this.repo = repo;
    }

    // ===============================
    //   GET TODOS (público para inter-service)
    // ===============================
    @GetMapping
    public List<Camion> getAll() {
        return repo.findAll();
    }

    // ===============================
    //   GET POR ID (público para inter-service)
    // ===============================
    @GetMapping("/{id}")
    public Camion getById(@PathVariable Integer id) {
        return repo.findById(id).orElse(null);
    }

    // ===============================
    //   ADMIN
    //   CREAR CAMION
    // ===============================
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/crear")
    public Camion create(@RequestBody Camion camion) {
        return repo.save(camion);
    }

    // ===============================
    //   ADMIN
    //   EDITAR CAMION
    // ===============================
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/actualizar")
    public Camion update(@PathVariable Integer id, @RequestBody Camion camion) {
        camion.setIdCamion(id);
        return repo.save(camion);
    }

    // ===============================
    //   ADMIN
    //   ELIMINAR CAMION
    // ===============================
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        repo.deleteById(id);
    }

    // ===============================
    //   ADMIN
    //   ACTUALIZAR DISPONIBILIDAD
    // ===============================
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/disponibilidad")
    public ResponseEntity<Camion> actualizarDisponibilidad(
            @PathVariable Integer id,
            @RequestParam boolean valor) {

        Camion camion = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Camión no encontrado"));

        camion.setDisponible(valor);
        repo.save(camion);

        return ResponseEntity.ok(camion);
    }

    // ===============================
    //   ADMIN
    //   CAMIONES DISPONIBLES
    // ===============================
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/disponibles")
    public List<Camion> getCamionesDisponibles() {
        return repo.findByDisponibleTrue();
    }
}
