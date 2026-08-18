package tp.bakend.ms_logistica.dto.ruta;

import lombok.Data;
@Data
public class TramoTentativoDTO {
    private String origen;
    private String destino;
    private double distanciaKm;
    private String duracion;
    private double costo;
}

