package tp.bakend.ms_logistica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp.bakend.ms_logistica.model.Ruta;

import java.util.Optional;

@Repository
public interface RutaRepository extends JpaRepository<Ruta, Integer> {
    Optional<Ruta> findBySolicitudId(Integer solicitudId);
}

