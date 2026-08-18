package tp.bakend.ms_logistica.service.Clients;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tp.bakend.ms_logistica.dto.CamionDTO;
import tp.bakend.ms_logistica.dto.ClienteDTO;
import tp.bakend.ms_logistica.dto.ContenedorDTO;

@Service
public class InventarioRestClient {

    private final RestClient restClient;

    public InventarioRestClient() {
        // ⚠️ ms-inventario corre en el puerto 8082 (nombre del contenedor Docker)
        this.restClient = RestClient.builder()
                .baseUrl("http://ms-inventario:8082")
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    /**
     * Extrae el token JWT del contexto de seguridad actual
     */
    private String getJwtToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            return jwt.getTokenValue();
        }
        System.err.println("⚠️ No se encontró token JWT en el contexto de seguridad");
        return null;
    }

    // ======================
    //  CLIENTES
    // ======================
    public ClienteDTO obtenerClientePorId(Integer idCliente) {
        try {
            String token = getJwtToken();
            return restClient.get()
                    .uri("/clientes/{id}", idCliente)
                    .header("Authorization", token != null ? "Bearer " + token : "")
                    .retrieve()
                    .body(ClienteDTO.class);
        } catch (Exception e) {
            System.err.println("⚠️ No se encontró cliente con ID " + idCliente + ": " + e.getMessage());
            return null;
        }
    }

    public ClienteDTO crearCliente(ClienteDTO cliente) {
        try {
            String token = getJwtToken();
            return restClient.post()
                    .uri("/clientes")
                    .header("Authorization", token != null ? "Bearer " + token : "")
                    .body(cliente)
                    .retrieve()
                    .body(ClienteDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al crear cliente en ms-inventario: " + e.getMessage());
        }
    }

    // ======================
    //  CONTENEDORES
    // ======================
    public ContenedorDTO obtenerContenedorPorId(Integer idContenedor) {
        try {
            String token = getJwtToken();
            return restClient.get()
                    .uri("/contenedores/{id}", idContenedor)
                    .header("Authorization", token != null ? "Bearer " + token : "")
                    .retrieve()
                    .body(ContenedorDTO.class);
        } catch (Exception e) {
            System.err.println("⚠️ No se encontró contenedor con ID " + idContenedor + ": " + e.getMessage());
            return null;
        }
    }

    public ContenedorDTO crearContenedor(ContenedorDTO contenedor) {
        try {
            String token = getJwtToken();
            return restClient.post()
                    .uri("/contenedores")
                    .header("Authorization", token != null ? "Bearer " + token : "")
                    .body(contenedor)
                    .retrieve()
                    .body(ContenedorDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al crear contenedor en ms-inventario: " + e.getMessage());
        }
    }


    public CamionDTO obtenerCamionPorId(Integer idCamion) {
        try {
            String token = getJwtToken();
            return restClient.get()
                    .uri("/camiones/{id}", idCamion)
                    .header("Authorization", token != null ? "Bearer " + token : "")
                    .retrieve()
                    .body(CamionDTO.class);
        } catch (Exception e) {
            System.err.println("⚠️ No se encontró camión con ID " + idCamion);
            return null;
        }
    }

    public void actualizarDisponibilidadCamion(Integer idCamion, boolean disponible) {
        try {
            String token = getJwtToken();
            restClient.put()
                    .uri("/camiones/{id}/disponibilidad?valor={disponible}", idCamion, disponible)
                    .header("Authorization", token != null ? "Bearer " + token : "")
                    .retrieve()
                    .toBodilessEntity();
            System.out.println("🚚 Estado del camión " + idCamion + " actualizado a disponible=" + disponible);
        } catch (Exception e) {
            System.err.println("❌ Error al actualizar disponibilidad del camión: " + e.getMessage());
        }
    }

    public java.util.List<CamionDTO> obtenerCamionesDisponibles() {
        try {
            String token = getJwtToken();
            return restClient.get()
                    .uri("/camiones/disponibles")
                    .header("Authorization", token != null ? "Bearer " + token : "")
                    .retrieve()
                    .body(new org.springframework.core.ParameterizedTypeReference<java.util.List<CamionDTO>>() {});
        } catch (Exception e) {
            System.err.println("⚠️ Error al obtener camiones disponibles: " + e.getMessage());
            return java.util.Collections.emptyList();
        }
    }

}
