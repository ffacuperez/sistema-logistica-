package tp.bakend.ms_logistica.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tp.bakend.ms_logistica.model.Deposito;
import tp.bakend.ms_logistica.repository.DepositoRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DepositoService {

    private final DepositoRepository depositoRepository;

    /**
     * REGLA DE NEGOCIO: Gestión de depósitos según requerimientos del TPI
     * - Buscar depósitos disponibles para rutas
     * - Obtener costos de estadía por depósito
     * - Validar disponibilidad y capacidad
     */

    /**
     * Obtiene todos los depósitos disponibles para planificación de rutas
     */
    public List<Deposito> obtenerDepositosDisponibles() {
        return depositoRepository.findAll();
    }

    /**
     * Busca un depósito por su ubicación/dirección
     */
    public Optional<Deposito> buscarDepositoPorUbicacion(String direccion) {
        return depositoRepository.findAll().stream()
            .filter(d -> d.getUbicacion() != null && 
                        d.getUbicacion().getDireccion() != null &&
                        d.getUbicacion().getDireccion().toLowerCase().contains(direccion.toLowerCase()))
            .findFirst();
    }

    /**
     * Obtiene el costo de estadía diaria de un depósito específico
     * REGLA: "costo por estadía en depósito (por día)"
     */
    public double obtenerCostoEstadiaDiaria(Integer idDeposito) {
        Optional<Deposito> deposito = depositoRepository.findById(idDeposito);
        
        if (deposito.isPresent() && deposito.get().getCostoEstadiaDiario() != null) {
            return deposito.get().getCostoEstadiaDiario();
        }
        
        return 8000.0; // $8000/día por defecto
    }

    /**
     * Valida si un depósito puede manejar un contenedor específico
     * (capacidad, disponibilidad, etc.)
     */
    public boolean validarCapacidadDeposito(Integer idDeposito, double pesoContenedor, double volumenContenedor) {
        Optional<Deposito> deposito = depositoRepository.findById(idDeposito);
        if (deposito.isEmpty()) {
            return false;
        }
        
        // TODO: Implementar validaciones específicas cuando se definan los atributos de capacidad
        // Por ahora asumimos que todos los depósitos pueden manejar cualquier contenedor
        return true;
    }

    /**
     * Obtiene depósitos ordenados por proximidad a una ubicación
     * (requiere implementación con GeoService si es necesario)
     */
    public List<Deposito> obtenerDepositosCercanos(String ubicacion) {
        // TODO: Implementar ordenamiento por proximidad usando GeoService
        // Por ahora devuelve todos los depósitos
        return obtenerDepositosDisponibles();
    }

    /**
     * Verifica si una dirección corresponde a un depósito registrado
     */
    public boolean esDireccionDeDeposito(String direccion) {
        return depositoRepository.findAll().stream()
            .anyMatch(d -> d.getUbicacion() != null && 
                          d.getUbicacion().getDireccion() != null &&
                          d.getUbicacion().getDireccion().equalsIgnoreCase(direccion));
    }

    /**
     * Obtiene un depósito por ID
     */
    public Optional<Deposito> obtenerDepositoPorId(Integer id) {
        return depositoRepository.findById(id);
    }
}
