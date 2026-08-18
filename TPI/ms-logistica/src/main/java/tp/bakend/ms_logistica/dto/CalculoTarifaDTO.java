package tp.bakend.ms_logistica.dto;

import lombok.Data;

@Data
public class CalculoTarifaDTO {
    private double cargosGestion;
    private double costosPorKilometro;
    private double costosCombustible;
    private double costosEstadias;
    private double costoTotal;
    private double kilometrosTotales;
    private Long tiempoTotalHoras;
    
    // Constructor vacío
    public CalculoTarifaDTO() {}
    
    // Constructor completo
    public CalculoTarifaDTO(double cargosGestion, double costosPorKilometro, 
                           double costosCombustible, double costosEstadias,
                           double costoTotal, double kilometrosTotales,
                           Long tiempoTotalHoras) {
        this.cargosGestion = cargosGestion;
        this.costosPorKilometro = costosPorKilometro;
        this.costosCombustible = costosCombustible;
        this.costosEstadias = costosEstadias;
        this.costoTotal = costoTotal;
        this.kilometrosTotales = kilometrosTotales;
        this.tiempoTotalHoras = tiempoTotalHoras;
    }
}
