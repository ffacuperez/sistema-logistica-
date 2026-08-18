package tp.bakend.ms_inventario.controller;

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

import tp.bakend.ms_inventario.model.Cliente;
import tp.bakend.ms_inventario.repository.ClienteRepository;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteRepository repo;

    public ClienteController(ClienteRepository repo) {
        this.repo = repo;
    }

    // ===============================
    //   ADMIN
    //   GET TODOS
    // ===============================
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<Cliente> getAll() {
        return repo.findAll();
    }

    // ===============================
    //   ADMIN
    //   GET POR ID
    // ===============================
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public Cliente getById(@PathVariable Integer id) {
        return repo.findById(id).orElse(null);
    }

    // ===============================
    //   ADMIN
    //   CREAR CLIENTE
    // ===============================
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/crear")
    public Cliente create(@RequestBody Cliente cliente) {
        return repo.save(cliente);
    }

    // ===============================
    //   ADMIN
    //   EDITAR CLIENTE
    // ===============================
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/actualizar")
    public Cliente update(@PathVariable Integer id, @RequestBody Cliente cliente) {
        cliente.setIdCliente(id);
        return repo.save(cliente);
    }

    // ===============================
    //   ADMIN
    //   ELIMINAR CLIENTE
    // ===============================
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        repo.deleteById(id);
    }
}
