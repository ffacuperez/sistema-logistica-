package tp.bakend.ms_inventario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tp.bakend.ms_inventario.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> { }

