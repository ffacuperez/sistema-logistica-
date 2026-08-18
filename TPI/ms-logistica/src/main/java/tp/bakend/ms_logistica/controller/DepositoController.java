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

import tp.bakend.ms_logistica.model.Deposito;
import tp.bakend.ms_logistica.repository.DepositoRepository;

@RestController
@RequestMapping("/depositos")
public class DepositoController {

    private final DepositoRepository depositoRepository;

    public DepositoController(DepositoRepository depositoRepository) {
        this.depositoRepository = depositoRepository;
    }

    // ====== LECTURAS (CLIENTE o ADMIN) ======
    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @GetMapping
    public List<Deposito> getAll() {
        return depositoRepository.findAll();
    }

    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @GetMapping("/{id}")
    public Deposito getById(@PathVariable Integer id) {
        return depositoRepository.findById(id).orElse(null);
    }

    // ====== ALTAS / CAMBIOS (solo ADMIN) ======
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Deposito create(@RequestBody Deposito deposito) {
        return depositoRepository.save(deposito);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Deposito update(@PathVariable Integer id, @RequestBody Deposito deposito) {
        deposito.setIdDeposito(id);
        return depositoRepository.save(deposito);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        depositoRepository.deleteById(id);
    }
}
