package tp.bakend.ms_logistica.dto;
import lombok.*;

@Data
@AllArgsConstructor
public class ClienteDTO {
    private Integer idCliente;
    private String nombre;
    private String telefono;
    private String email;

}
