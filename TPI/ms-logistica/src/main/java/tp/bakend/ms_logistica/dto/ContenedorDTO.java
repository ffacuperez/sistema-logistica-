package tp.bakend.ms_logistica.dto;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContenedorDTO {

    private Integer idContenedor;
    private String tipo;
    private double peso;
    private double volumen;
    private String estado;

}

