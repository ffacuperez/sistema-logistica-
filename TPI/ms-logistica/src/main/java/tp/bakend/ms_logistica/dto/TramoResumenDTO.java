package tp.bakend.ms_logistica.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TramoResumenDTO {
    private Integer idTramo;
    private String origen;
    private String destino;
    private String estadoTramo;
    private double costoAproximado;
    private LocalDateTime fechaHoraInicio;
    private LocalDateTime fechaHoraFin;
}
