package tp.bakend.ms_logistica.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import lombok.*;

@Entity
@Table(name = "solicitud")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Solicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idSolicitud;

    private Integer idCliente;
    private Integer idContenedor;

    @Enumerated(EnumType.STRING)
    private EstadoSolicitud estado;

    private Double costoEstimado;
    private Integer tiempoEstimado;
    private Double costoFinal;
    private Integer tiempoReal;
    private LocalDateTime fechaCreacion;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "direccion", column = @Column(name = "origen_direccion")),
        @AttributeOverride(name = "latitud", column = @Column(name = "origen_latitud")),
        @AttributeOverride(name = "longitud", column = @Column(name = "origen_longitud"))
    })
    private Ubicacion origen;
    @Transient
    private Ruta ruta;


    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "direccion", column = @Column(name = "destino_direccion")),
        @AttributeOverride(name = "latitud", column = @Column(name = "destino_latitud")),
        @AttributeOverride(name = "longitud", column = @Column(name = "destino_longitud"))
    })
    private Ubicacion destino;

    public enum EstadoSolicitud {
        BORRADOR, PROGRAMADA, EN_TRANSITO, ENTREGADA
    }
}
