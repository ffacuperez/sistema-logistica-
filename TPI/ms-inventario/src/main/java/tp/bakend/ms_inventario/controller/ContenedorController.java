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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import tp.bakend.ms_inventario.dto.ContenedorRequestDTO;
import tp.bakend.ms_inventario.model.Contenedor;
import tp.bakend.ms_inventario.repository.ContenedorRepository;
import tp.bakend.ms_inventario.service.ContenedorService;

@RestController
@RequestMapping("/contenedores")
@RequiredArgsConstructor
public class ContenedorController {

    private final ContenedorRepository repo;
    private final ContenedorService contenedorService;

    // ============================
    //   CLIENTE + ADMIN
    //   CONSULTAR ESTADO
    // ============================

    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN')")
    @GetMapping("/{id}/consultar-estado")
    public String consultarEstado(@PathVariable Integer id) {
        return repo.findById(id)
                .map(Contenedor::getEstado)
                .orElse("No encontrado");
    }

    // ============================
    //   ADMIN
    //   GET TODOS LOS CONTENEDORES (público para inter-service)
    // ============================

    @GetMapping
    public List<Contenedor> getAll() {
        return repo.findAll();
    }

    // ============================
    //   GET POR ID (público para inter-service)
    // ============================

    @GetMapping("/{id}")
    public Contenedor getById(@PathVariable Integer id) {
        return repo.findById(id).orElse(null);
    }

    // ============================
    //   ADMIN
    //   CREAR CONTENEDOR
    // ============================

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Contenedor create(@RequestBody ContenedorRequestDTO contenedorDTO) {
        return contenedorService.crearContenedorDesdeDTO(contenedorDTO);
    }

    // ============================
    //   ADMIN
    //   ACTUALIZAR CONTENEDOR
    // ============================

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Contenedor update(@PathVariable Integer id, @RequestBody Contenedor contenedor) {
        contenedor.setIdContenedor(id);
        return repo.save(contenedor);
    }

    // ============================
    //   ADMIN
    //   ELIMINAR CONTENEDOR
    // ============================

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        repo.deleteById(id);
    }

    // ============================
    //   ADMIN
    //   CONSULTAR PENDIENTES
    // ============================

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pendientes")
    public List<Contenedor> getPendientes(@RequestParam(required = false) String estado) {
        if (estado != null) {
            return repo.findByEstado(estado);
        }
        return repo.findByEstadoNot("ENTREGADO");
    }
}
