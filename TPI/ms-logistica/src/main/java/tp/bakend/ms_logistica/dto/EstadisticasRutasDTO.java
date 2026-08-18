package tp.bakend.ms_logistica.dto;

import lombok.Data;

@Data
public class EstadisticasRutasDTO {
    private int totalRutas;
    private int pendientes;
    private int programadas;
    private int enTransito;
    private int completadas;
    private double tiempoPromedio;
    private double costoPromedio;
    
    // Constructor vacío
    public EstadisticasRutasDTO() {}
    
    // Constructor completo
    public EstadisticasRutasDTO(int totalRutas, int pendientes, int programadas, 
                               int enTransito, int completadas,
                               double tiempoPromedio, double costoPromedio) {
        this.totalRutas = totalRutas;
        this.pendientes = pendientes;
        this.programadas = programadas;
        this.enTransito = enTransito;
        this.completadas = completadas;
        this.tiempoPromedio = tiempoPromedio;
        this.costoPromedio = costoPromedio;
    }
}
