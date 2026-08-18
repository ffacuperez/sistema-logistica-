package tp.bakend.ms_inventario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp.bakend.ms_inventario.model.Contenedor;
import java.util.List;

@Repository
public interface ContenedorRepository extends JpaRepository<Contenedor, Integer> {

    List<Contenedor> findByEstadoNot(String estado);
    List<Contenedor> findByEstado(String estado);}
