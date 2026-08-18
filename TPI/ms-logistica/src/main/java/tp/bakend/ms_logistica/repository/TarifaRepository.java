package tp.bakend.ms_logistica.repository;


import tp.bakend.ms_logistica.model.Tarifa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TarifaRepository extends JpaRepository<Tarifa, Integer> {
Tarifa findByDescripcion(String descripcion);
}

