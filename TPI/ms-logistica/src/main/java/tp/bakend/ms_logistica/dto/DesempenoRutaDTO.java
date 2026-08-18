package tp.bakend.ms_logistica.dto;

import lombok.Data;

@Data
public class DesempenoRutaDTO {
    private Integer idRuta;
    private int tramosCompletados;
    private int tramosTotales;
    private int tramosEnProgreso;
    private double porcentajeCompletado;
    
    // Constructor vacío
    public DesempenoRutaDTO() {}
    
    // Constructor completo
    public DesempenoRutaDTO(Integer idRuta, int tramosCompletados, int tramosTotales, 
                           int tramosEnProgreso, double porcentajeCompletado) {
        this.idRuta = idRuta;
        this.tramosCompletados = tramosCompletados;
        this.tramosTotales = tramosTotales;
        this.tramosEnProgreso = tramosEnProgreso;
        this.porcentajeCompletado = porcentajeCompletado;
    }
}
