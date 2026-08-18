package tp.bakend.ms_inventario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tp.bakend.ms_inventario.model.Camion;
import java.util.List;

public interface CamionRepository extends JpaRepository<Camion, Integer> {
    
    List<Camion> findByDisponibleTrue();
    
}
