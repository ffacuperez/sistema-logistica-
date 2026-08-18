package tp.bakend.ms_inventario.controller;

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
        return Map.of(
            "username", jwt.getClaim("preferred_username"),
            "realm_roles", ((Map<String, Object>) jwt.getClaims()
                .getOrDefault("realm_access", Map.of())).getOrDefault("roles", List.of()),
            "azp", jwt.getClaim("azp"),
            "aud", jwt.getAudience()
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @GetMapping("/user/ping")
    public String userPing() { return "pong-user"; }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/ping")
    public String adminPing() { return "pong-admin"; }
}
