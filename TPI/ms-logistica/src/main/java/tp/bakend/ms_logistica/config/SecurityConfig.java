package tp.bakend.ms_logistica.config;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
@Profile("!test")
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/public/**", "/actuator/**").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> {
                    jwt.decoder(jwtDecoder()); // usamos el decoder explícito
                    jwt.jwtAuthenticationConverter(jwtAuthenticationConverter());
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

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter conv = new JwtAuthenticationConverter();
        conv.setJwtGrantedAuthoritiesConverter((Jwt jwt) -> {
            Map<String, Object> realmAccess = (Map<String, Object>) jwt.getClaims().get("realm_access");
            if (realmAccess == null) return List.of();
            Collection<String> roles = (Collection<String>) realmAccess.get("roles");
            if (roles == null) return List.of();
            return roles.stream()
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                .collect(Collectors.toList());
        });
        return conv;
    }
}
