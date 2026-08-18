package tp.bakend.ms_logistica.service.maps;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import lombok.RequiredArgsConstructor;
import tp.bakend.ms_logistica.dto.maps.DistanciaDTO;

@Service
@RequiredArgsConstructor
public class GeoService {

    @Value("${google.maps.apikey}")
    private String apikey;

    private final RestClient restClient;

    public DistanciaDTO calcularDistancia(String origen, String destino) throws Exception {
        String url = "/distancematrix/json?origins=" + origen +
                     "&destinations=" + destino +
                     "&units=metric&key=" + apikey;

        ResponseEntity<String> response = restClient.get()
                .uri(url)
                .retrieve()
                .toEntity(String.class);

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.getBody());

        // Verificar el status general de la respuesta
        String overallStatus = root.path("status").asText();
        if ("REQUEST_DENIED".equals(overallStatus) || "INVALID_REQUEST".equals(overallStatus)) {
            String errorMsg = root.path("error_message").asText("API key no habilitada o inválida");
            throw new RuntimeException("❌ Google Maps API: " + overallStatus + " - " + errorMsg);
        }

        // Verificar que haya rows
        JsonNode rows = root.path("rows");
        if (rows.isEmpty() || !rows.has(0)) {
            throw new RuntimeException("❌ Google Maps API no devolvió rutas para: " + origen + " → " + destino);
        }

        JsonNode elements = rows.get(0).path("elements");
        if (elements.isEmpty() || !elements.has(0)) {
            throw new RuntimeException("❌ Google Maps API no devolvió elementos de distancia");
        }

        String status = elements.get(0).path("status").asText();

        if (!"OK".equals(status)) {
            throw new RuntimeException("❌ Google Maps no pudo calcular la distancia (" + status + ")");
        }

        String distancia = elements.get(0).path("distance").path("text").asText();
        String duracion = elements.get(0).path("duration").path("text").asText();

        DistanciaDTO dto = new DistanciaDTO();
        dto.setOrigen(origen);
        dto.setDestino(destino);
        dto.setKilometros(distancia);
        dto.setDuracionTexto(duracion);

        return dto;
    }
}
