package tp.bakend.ms_inventario.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "camion")
@Data
public class Camion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idCamion;

    private String dominio;              // patente
    private String nombreTransportista;
    private String telefono;

    private BigDecimal capacidadPeso;
    private BigDecimal capacidadVolumen;
    private BigDecimal consumoCombustible; // litros/km
    private BigDecimal costoKm;            // costo base por km

    private boolean disponible;
}
