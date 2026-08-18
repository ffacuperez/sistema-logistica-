package tp.bakend.ms_logistica.model;

import jakarta.persistence.*;
import java.util.List;


import lombok.*;

@Entity
@Table(name = "ruta")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Ruta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idRuta;

    // Relación con solicitud según enunciado
    @Column(name = "id_solicitud", nullable = false)
    private Integer solicitudId;

    @OneToMany(mappedBy = "ruta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Tramo> tramos;

    private Integer cantidadTramos;
    private Integer cantidadDepositos;
}
