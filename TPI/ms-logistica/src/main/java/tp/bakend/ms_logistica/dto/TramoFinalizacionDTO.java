package tp.bakend.ms_logistica.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TramoFinalizacionDTO {
    
    private LocalDateTime fechaHoraFin;
    
    private String observaciones; // Motivos de desvíos, demoras, etc.
    
    // Para estadías en depósitos (si aplica)
    private LocalDateTime fechaLlegadaDeposito;
    private LocalDateTime fechaSalidaDeposito;
}
