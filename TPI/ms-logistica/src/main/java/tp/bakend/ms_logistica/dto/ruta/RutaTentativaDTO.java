package tp.bakend.ms_logistica.dto.ruta;

import lombok.Data;

import java.util.List;

@Data
public class RutaTentativaDTO {
    private String tipo; // directa, con depósito, etc.
    private List<TramoTentativoDTO> tramos;
    private double costoTotal;
    private String tiempoTotal;
}
