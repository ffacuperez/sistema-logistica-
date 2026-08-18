package tp.bakend.ms_inventario.dto;

import java.math.BigDecimal;

import lombok.Data;

// ContenedorRequestDTO.java
@Data // (o usar getters/setters)
public class ContenedorRequestDTO {
    // Aquí mapearán los campos del Body, incluyendo el ID del cliente
    private BigDecimal peso;
    private BigDecimal volumen;
    private String estado;
    private Integer idCliente; // <-- Este es el campo que recibes del JSON
}
