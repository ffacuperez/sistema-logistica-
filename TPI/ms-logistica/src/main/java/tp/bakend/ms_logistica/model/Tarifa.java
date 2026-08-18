package tp.bakend.ms_logistica.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tarifa")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Tarifa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTarifa;

    private String descripcion;
    private Double valor;

    @Enumerated(EnumType.STRING)
    private TipoTarifa tipo;

    public enum TipoTarifa {
        FIJA, VARIABLE
    }

    // =================
    // CONSTANTES DE DESCRIPCIÓN (solo datos, sin lógica de acceso)
    // =================
    
    public static final String DESC_CARGO_GESTION = "Cargo de gestión por tramo";
    public static final String DESC_COSTO_KM_BASE = "Costo base por km";
    public static final String DESC_COMBUSTIBLE = "Combustible por litro";
    public static final String DESC_ESTADIA_DEPOSITO = "Costo diario depósito";
    
    // =================
    // MÉTODOS DE UTILIDAD PUROS (sin dependencias externas)
    // =================
    
    /**
     * Verifica si esta tarifa es del tipo especificado por descripción
     */
    public boolean esDelTipo(String descripcionBuscada) {
        return this.descripcion != null && this.descripcion.equals(descripcionBuscada);
    }
    
    /**
     * Calcula el costo para una cantidad específica
     */
    public double calcularCostoPara(double cantidad) {
        if (this.valor == null) {
            return 0.0;
        }
        return this.valor * cantidad;
    }
    
    /**
     * Obtiene el valor por defecto según el tipo de tarifa
     * Este método NO accede a base de datos, solo devuelve constantes
     */
    public static double obtenerValorPorDefecto(String descripcion) {
        return switch (descripcion) {
            case DESC_CARGO_GESTION -> 5000.0;
            case DESC_COSTO_KM_BASE -> 500.0;
            case DESC_COMBUSTIBLE -> 1000.0;
            case DESC_ESTADIA_DEPOSITO -> 8000.0;
            default -> 0.0;
        };
    }

}

