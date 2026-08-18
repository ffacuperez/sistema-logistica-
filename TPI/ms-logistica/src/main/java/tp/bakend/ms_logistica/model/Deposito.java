package tp.bakend.ms_logistica.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "deposito")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Deposito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idDeposito;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "direccion", column = @Column(name = "direccion")),
        @AttributeOverride(name = "latitud", column = @Column(name = "direccion_latitud")),
        @AttributeOverride(name = "longitud", column = @Column(name = "direccion_longitud"))
    })
    private Ubicacion ubicacion;
    private String nombre;
    private Double costoEstadiaDiario;

}
