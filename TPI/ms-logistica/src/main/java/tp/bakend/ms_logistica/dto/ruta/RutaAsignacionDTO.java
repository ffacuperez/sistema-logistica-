package tp.bakend.ms_logistica.dto.ruta;

import lombok.Data;
import java.util.List;

@Data
public class RutaAsignacionDTO {
    private String tipo;
    private double costoTotal;
    private String tiempoTotal;
    private List<TramoTentativoDTO> tramos;
}
