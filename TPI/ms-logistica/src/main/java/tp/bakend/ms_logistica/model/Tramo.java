package tp.bakend.ms_logistica.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "tramo")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Tramo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTramo;

    @ManyToOne
    @JoinColumn(name = "id_ruta")
    private Ruta ruta;

    private Integer idCamion;
    private String estadoTramo;
    
    // Tipo de tramo según enunciado: origen-deposito, deposito-deposito, deposito-destino, origen-destino
    private String tipo;

    // Ubicación de origen
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "direccion", column = @Column(name = "origen_direccion")),
        @AttributeOverride(name = "latitud", column = @Column(name = "origen_latitud")),
        @AttributeOverride(name = "longitud", column = @Column(name = "origen_longitud"))
    })
    private Ubicacion origen;

    // Ubicación de destino
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "direccion", column = @Column(name = "destino_direccion")),
        @AttributeOverride(name = "latitud", column = @Column(name = "destino_latitud")),
        @AttributeOverride(name = "longitud", column = @Column(name = "destino_longitud"))
    })
    private Ubicacion destino;

    // Costos según enunciado
    private Double costoAproximado;  // Costo estimado del tramo
    private Double costoReal;        // Costo real del tramo
    private LocalDateTime fechaHoraInicio;
    private LocalDateTime fechaHoraFin;
    
    // Distancia calculada con Google Maps (pre-calculada)
    private Double distanciaEstimada;

}
