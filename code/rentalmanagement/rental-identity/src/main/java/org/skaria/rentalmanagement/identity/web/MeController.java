package org.skaria.rentalmanagement.identity.web;

import org.skaria.rentalmanagement.security.RentalOidcUser;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/me")
public class MeController {

    private final RoleHierarchy roleHierarchy;

    public MeController(RoleHierarchy roleHierarchy) {
        this.roleHierarchy = roleHierarchy;
    }

    @GetMapping
    public MeResponse me(@AuthenticationPrincipal RentalOidcUser user) {
        List<String> roles = roleHierarchy.getReachableGrantedAuthorities(user.getAuthorities()).stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a != null && a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .distinct()
                .sorted()
                .toList();
        return new MeResponse(user.getAppUserId(), user.displayName(), user.getEmail(), roles);
    }
}
