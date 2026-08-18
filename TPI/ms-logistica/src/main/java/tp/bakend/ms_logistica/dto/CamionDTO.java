package tp.bakend.ms_logistica.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CamionDTO {

    private Integer idCamion;
    private String dominio;
    private String nombreTransportista;
    private String telefono;
    private double capacidadPeso;
    private double capacidadVolumen;
    private double consumoCombustible;
    private double costoKm;
    private Boolean disponible;
}


