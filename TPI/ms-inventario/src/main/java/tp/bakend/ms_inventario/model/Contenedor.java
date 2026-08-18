package tp.bakend.ms_inventario.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "contenedor")
@Data
public class Contenedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idContenedor;

    private BigDecimal peso;
    private BigDecimal volumen;
    private String estado;   // disponible, en_transito, entregado, etc.
    @ManyToOne
    @JoinColumn(name = "idCliente")
    private Cliente cliente;
}
