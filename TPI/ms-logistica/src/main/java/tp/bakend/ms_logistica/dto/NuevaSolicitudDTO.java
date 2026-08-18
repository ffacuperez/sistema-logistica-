package tp.bakend.ms_logistica.dto;

import lombok.Data;
import tp.bakend.ms_logistica.model.Solicitud;
import tp.bakend.ms_logistica.model.Ubicacion;

@Data
public class NuevaSolicitudDTO {
    private Integer idCliente;
    private Integer idContenedor;
    private Ubicacion origen;
    private Ubicacion destino;
    private Solicitud.EstadoSolicitud estado;
}

