package tp.bakend.ms_logistica.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tp.bakend.ms_logistica.model.Tarifa;
import tp.bakend.ms_logistica.repository.TarifaRepository;

@RestController
@RequestMapping("/tarifas")
public class TarifaController {

    private final TarifaRepository tarifaRepository;

    public TarifaController(TarifaRepository tarifaRepository) {
        this.tarifaRepository = tarifaRepository;
    }

    // ====== LECTURAS (CLIENTE o ADMIN) ======
    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @GetMapping
    public List<Tarifa> getAll() {
        return tarifaRepository.findAll();
    }

    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @GetMapping("/{id}")
    public Tarifa getById(@PathVariable Integer id) {
        return tarifaRepository.findById(id).orElse(null);
    }

    // ====== ALTAS / CAMBIOS (solo ADMIN) ======
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Tarifa create(@RequestBody Tarifa tarifa) {
        return tarifaRepository.save(tarifa);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Tarifa update(@PathVariable Integer id, @RequestBody Tarifa tarifa) {
        tarifa.setIdTarifa(id);
        return tarifaRepository.save(tarifa);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        tarifaRepository.deleteById(id);
    }
}

