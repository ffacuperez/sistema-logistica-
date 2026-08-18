package tp.bakend.ms_logistica.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/secured")
public class SecurityProbeController {

    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
        Map<String, Object> realm = (Map<String, Object>) jwt.getClaims()
                .getOrDefault("realm_access", Map.of());
        Object roles = realm.getOrDefault("roles", List.of());
        return Map.of(
                "username", jwt.getClaim("preferred_username"),
                "realm_roles", roles,
                "azp", jwt.getClaim("azp"),
                "aud", jwt.getAudience()
        );
    }

    // Para cualquiera con CLIENTE o ADMIN
    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN')")
    @GetMapping("/user/ping")
    public String userPing() { return "pong-user-logistica"; }

    // Solo ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/ping")
    public String adminPing() { return "pong-admin-logistica"; }
}
