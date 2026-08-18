package tp.bakend.ms_logistica.dto;
import lombok.*;

@Data
@AllArgsConstructor
public class UbicacionDTO {
    private Integer idUbicacion;
    private String direccion;
    private String latitud;
    private String longitud;
}

