package tp.bakend.ms_inventario.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tp.bakend.ms_inventario.model.Camion;
import tp.bakend.ms_inventario.model.Cliente;
import tp.bakend.ms_inventario.model.Contenedor;
import tp.bakend.ms_inventario.repository.CamionRepository;
import tp.bakend.ms_inventario.repository.ClienteRepository;
import tp.bakend.ms_inventario.repository.ContenedorRepository;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataLoader {
/*   
    @Bean
    public CommandLineRunner loadData(
            ClienteRepository clienteRepo,
            CamionRepository camionRepo,
            ContenedorRepository contenedorRepo
    ) {
        return args -> {

            // ---------- CLIENTES ----------
            Cliente c1 = new Cliente();
            c1.setNombre("Juan Pérez");
            c1.setTelefono("351-1111111");
            c1.setEmail("juan.perez@gmail.com");
            c1.setDireccion("Av. Colón 1200, Córdoba");

            Cliente c2 = new Cliente();
            c2.setNombre("María López");
            c2.setTelefono("351-2222222");
            c2.setEmail("maria.lopez@gmail.com");
            c2.setDireccion("Bv. San Juan 800, Córdoba");

            clienteRepo.saveAll(List.of(c1, c2));

            // ---------- CAMIONES ----------
            Camion cam1 = new Camion();
            cam1.setDominio("ABC123");
            cam1.setNombreTransportista("Carlos Gómez");
            cam1.setTelefono("351-3333333");
            cam1.setCapacidadPeso(BigDecimal.valueOf(20000));
            cam1.setCapacidadVolumen(BigDecimal.valueOf(40));
            cam1.setConsumoCombustible(BigDecimal.valueOf(0.35)); // litros/km
            cam1.setCostoKm(BigDecimal.valueOf(250));
            cam1.setDisponible(true);

            Camion cam2 = new Camion();
            cam2.setDominio("XYZ789");
            cam2.setNombreTransportista("Luciano Torres");
            cam2.setTelefono("351-4444444");
            cam2.setCapacidadPeso(BigDecimal.valueOf(15000));
            cam2.setCapacidadVolumen(BigDecimal.valueOf(30));
            cam2.setConsumoCombustible(BigDecimal.valueOf(0.28));
            cam2.setCostoKm(BigDecimal.valueOf(220));
            cam2.setDisponible(true);

            camionRepo.saveAll(List.of(cam1, cam2));

            // ---------- CONTENEDORES ----------
            Contenedor cont1 = new Contenedor();
            cont1.setPeso(BigDecimal.valueOf(12000));
            cont1.setVolumen(BigDecimal.valueOf(25));
            cont1.setEstado("Disponible");
            cont1.setCliente(c1);

            Contenedor cont2 = new Contenedor();
            cont2.setPeso(BigDecimal.valueOf(8000));
            cont2.setVolumen(BigDecimal.valueOf(18));
            cont2.setEstado("Disponible");
            cont2.setCliente(c2);

            Contenedor cont3 = new Contenedor();
            cont3.setPeso(BigDecimal.valueOf(15000));
            cont3.setVolumen(BigDecimal.valueOf(30));
            cont3.setEstado("En depósito");
            cont3.setCliente(c1);

            contenedorRepo.saveAll(List.of(cont1, cont2, cont3));

            System.out.println("✅ Datos de prueba cargados correctamente en ms-inventario.");
        };
    }*/ 
}

