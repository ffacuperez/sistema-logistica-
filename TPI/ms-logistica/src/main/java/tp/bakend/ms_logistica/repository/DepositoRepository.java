package tp.bakend.ms_logistica.repository;


import tp.bakend.ms_logistica.model.Deposito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DepositoRepository extends JpaRepository<Deposito, Integer> {
Deposito findByNombre(String nombre);}
