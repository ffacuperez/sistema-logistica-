package tp.bakend.ms_inventario.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

import tp.bakend.ms_inventario.dto.ContenedorRequestDTO;
import tp.bakend.ms_inventario.model.Cliente;
import tp.bakend.ms_inventario.model.Contenedor;
import tp.bakend.ms_inventario.repository.ClienteRepository;
import tp.bakend.ms_inventario.repository.ContenedorRepository;

@Service
@RequiredArgsConstructor
public class ContenedorService {

    private final ContenedorRepository contenedorRepo;
    private final ClienteRepository clienteRepo;

    /**
     * Crea un Contenedor a partir de un DTO que trae el idCliente.
     */
    @Transactional
    public Contenedor crearContenedorDesdeDTO(ContenedorRequestDTO dto) {
        // 1) Buscar el cliente por id (lanza IllegalArgumentException si no existe)
        Cliente cliente = clienteRepo.findById(dto.getIdCliente())
            .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado: " + dto.getIdCliente()));

        // 2) Crear y mapear la entidad Contenedor
        Contenedor nuevo = new Contenedor();
        nuevo.setPeso(dto.getPeso());
        nuevo.setVolumen(dto.getVolumen());
        nuevo.setEstado(dto.getEstado());
        nuevo.setCliente(cliente);

        // 3) Guardar y retornar
        return contenedorRepo.save(nuevo);
    }
}
