package tp.bakend.ms_logistica.model;

import jakarta.persistence.Embeddable;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class Ubicacion {
    private String direccion;
    private String latitud;
    private String longitud;

}

