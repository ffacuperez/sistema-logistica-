package tp.bakend.ms_logistica.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tp.bakend.ms_logistica.model.Tarifa;
import tp.bakend.ms_logistica.model.Deposito;
import tp.bakend.ms_logistica.model.Ubicacion;
import tp.bakend.ms_logistica.repository.TarifaRepository;
import tp.bakend.ms_logistica.repository.DepositoRepository;



@Configuration
public class DataLoaderLogistica {
   
    @Bean
    CommandLineRunner initData(TarifaRepository tarifaRepo, DepositoRepository depositoRepo) {
        return args -> {
            System.out.println("🚀 Verificando datos del ms-logística...");

            // Verificar si ya hay datos cargados (por init-logistica.sql)
            long totalTarifas = tarifaRepo.count();
            long totalDepositos = depositoRepo.count();

            System.out.println("📊 Estado actual de la base de datos:");
            System.out.println("   - Tarifas: " + totalTarifas);
            System.out.println("   - Depósitos: " + totalDepositos);

            // Solo cargar datos si la BD está vacía (sin init-logistica.sql)
            if (totalTarifas == 0 && totalDepositos == 0) {
                System.out.println("📝 Base de datos vacía - Cargando datos básicos...");
                
                // Tarifas básicas de fallback
                tarifaRepo.save(new Tarifa(null, "Combustible por litro", 1000.0, Tarifa.TipoTarifa.FIJA));
                tarifaRepo.save(new Tarifa(null, "Costo base por km", 500.0, Tarifa.TipoTarifa.FIJA));
                tarifaRepo.save(new Tarifa(null, "Cargo de gestión por tramo", 5000.0, Tarifa.TipoTarifa.FIJA));
                tarifaRepo.save(new Tarifa(null, "Costo diario depósito", 8000.0, Tarifa.TipoTarifa.FIJA));
                
                // Depósito básico de fallback
                Deposito deposito = new Deposito();
                deposito.setNombre("Depósito Central Córdoba");
                deposito.setCostoEstadiaDiario(8000.0);
                deposito.setUbicacion(new Ubicacion("Av. Circunvalación 500, Córdoba", "-31.4201", "-64.1888"));
                depositoRepo.save(deposito);
                
                System.out.println("✅ Datos básicos de fallback cargados (4 tarifas, 1 depósito)");
            } else {
                System.out.println("✅ Base de datos ya contiene datos - DataLoader no necesario");
                System.out.println("   (Los datos fueron cargados por init-logistica.sql o ejecuciones previas)");
            }

            System.out.println("🎉 Verificación del ms-logística completada");
        };
    }
}
