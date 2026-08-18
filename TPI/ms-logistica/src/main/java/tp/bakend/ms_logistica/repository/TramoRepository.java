package tp.bakend.ms_logistica.repository;


import tp.bakend.ms_logistica.model.Tramo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TramoRepository extends JpaRepository<Tramo, Integer> {
    List<Tramo> findByIdCamion(Integer idCamion);
    List<Tramo> findByEstadoTramo(String idEstadoTramo);
    List<Tramo> findByRutaIdRuta(Integer idRuta);
}
