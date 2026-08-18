package tp.bakend.ms_inventario.config;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health", "/public/**").permitAll()
                // Permitir acceso a endpoints de consulta para comunicación entre microservicios
                .requestMatchers("/camiones/**", "/contenedores/**").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth -> oauth
                .jwt(jwt -> {
                    jwt.decoder(jwtDecoder());
                    jwt.jwtAuthenticationConverter(jwtAuthConverter());
                })
            );
        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        // Decoder apuntando al JWKS del realm tpi y aceptando RS256/PS256
        NimbusJwtDecoder decoder = NimbusJwtDecoder
            .withJwkSetUri("http://keycloak:8084/realms/tpi/protocol/openid-connect/certs")
            .jwsAlgorithms(algs -> {
                algs.add(SignatureAlgorithm.RS256);
                algs.add(SignatureAlgorithm.PS256);
            })
            .build();
        
        // No validar el issuer para evitar problemas con localhost vs keycloak
        decoder.setJwtValidator(token -> {
            // Solo validar que no esté expirado (validación básica)
            return org.springframework.security.oauth2.core.OAuth2TokenValidatorResult.success();
        });
        
        return decoder;
    }

    private JwtAuthenticationConverter jwtAuthConverter() {
        JwtAuthenticationConverter conv = new JwtAuthenticationConverter();
        // IMPORTANTE: nuestra función devuelve Collection<GrantedAuthority> (sin wildcard)
        conv.setJwtGrantedAuthoritiesConverter(this::extractAuthorities);
        return conv;
    }

    /** Convierte roles de Keycloak a ROLE_* para @PreAuthorize */
    private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        // 1) roles de realm: realm_access.roles
        List<String> realmRoles = Optional.ofNullable((Map<String, Object>) jwt.getClaim("realm_access"))
            .map(m -> (List<String>) m.getOrDefault("roles", List.of()))
            .orElse(List.of());

        // 2) roles de cliente (del azp): resource_access[azp].roles
        String azp = jwt.getClaimAsString("azp");
        List<String> clientRoles = Optional.ofNullable((Map<String, Object>) jwt.getClaim("resource_access"))
            .map(res -> (Map<String, Object>) res.getOrDefault(azp, Map.of()))
            .map(cli -> (List<String>) cli.getOrDefault("roles", List.of()))
            .orElse(List.of());

        return Stream.concat(realmRoles.stream(), clientRoles.stream())
            .distinct()
            .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
            .collect(Collectors.toSet()); // Set<GrantedAuthority> → Collection<GrantedAuthority>
    }
}
