/*package tp.bakend.ms_logistica.dto.maps;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class DistanciaDTO {
    @Pattern(
        regexp = "^[-+]?([1-8]?\\d(\\.\\d+)?|90(\\.0+)?)$",
        message = "Latitud inválida. Debe estar entre -90 y 90."
    )
    private String origen;
    @Pattern(
        regexp = "^[-+]?([1-8]?\\d(\\.\\d+)?|90(\\.0+)?)$",
        message = "Latitud inválida. Debe estar entre -90 y 90."
    )
    private String destino;
    private String kilometros;
    private String duracionTexto;
}*/
package tp.bakend.ms_logistica.dto.maps;

import lombok.Data;

@Data
public class DistanciaDTO {
    private String origen;
    private String destino;
    private String kilometros;
    private String duracionTexto;
}

