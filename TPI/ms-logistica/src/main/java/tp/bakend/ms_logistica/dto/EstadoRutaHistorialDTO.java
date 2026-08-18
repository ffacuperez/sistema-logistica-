package tp.bakend.ms_logistica.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EstadoRutaHistorialDTO {
    private String estado;
    private LocalDateTime fechaEstado;
    private String descripcion;
    
    // Constructor vacío
    public EstadoRutaHistorialDTO() {}
    
    // Constructor completo
    public EstadoRutaHistorialDTO(String estado, LocalDateTime fechaEstado, String descripcion) {
        this.estado = estado;
        this.fechaEstado = fechaEstado;
        this.descripcion = descripcion;
    }
}
