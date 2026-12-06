package org.skaria.rentalmanagement.security;

import lombok.extern.slf4j.Slf4j;
import org.skaria.rentalmanagement.identity.service.ProvisionedUser;
import org.skaria.rentalmanagement.identity.service.AppUserProvisioningService;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
public class RentalOidcUserService implements OAuth2UserService<OidcUserRequest, OidcUser> {

    private static final Set<String> APPLICATION_ROLES =
            Set.of("ADMIN", "LANDLORD", "FAMILY_VIEWER");

    private final AppUserProvisioningService provisioningService;
    private final OidcUserService delegate = new OidcUserService();
    private final KeycloakRoleMapper roleMapper;

    public RentalOidcUserService(
            AppUserProvisioningService provisioningService, KeycloakRoleMapper roleMapper
    ) {
        this.provisioningService = provisioningService;
        this.roleMapper = roleMapper;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest request) throws OAuth2AuthenticationException {
        OidcUser oidcUser = delegate.loadUser(request);
        log.info("oidcUser........{}", oidcUser.getUserInfo(), oidcUser.getIdToken(), oidcUser.getClaims(), oidcUser.getAuthorities(), oidcUser.getFullName(), oidcUser.getPreferredUsername(), oidcUser.getEmail());
        Map<String, Object> claims = new HashMap<>(oidcUser.getClaims()); // ID token + userinfo merged
        Set<GrantedAuthority> authorities = roleMapper.map(claims);
        if (authorities.isEmpty()) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("access_denied", "User has no role for this application", null));
        }

        String issuer = oidcUser.getIssuer().toString();
        String subject = oidcUser.getSubject();
        String displayName = firstNonBlank(oidcUser.getFullName(), oidcUser.getPreferredUsername());

        ProvisionedUser user = provisioningService.provision(issuer, subject, displayName, oidcUser.getEmail());
        if (!user.active()) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("access_denied", "User is disabled", null));
        }

        return new RentalOidcUser(user.id(), authorities, oidcUser.getIdToken(), oidcUser.getUserInfo());
    }

    private static String firstNonBlank(String a, String b) {
        return (a != null && !a.isBlank()) ? a : b;
    }

    private static Set<GrantedAuthority> applicationAuthorities(
            OidcUser user
    ) {
        Set<GrantedAuthority> result = new HashSet<>();

        Object realmAccess =
                user.getIdToken().getClaims().get("realm_access");

        if (realmAccess instanceof Map<?, ?> access
                && access.get("roles") instanceof Collection<?> roles) {
            for (Object candidate : roles) {
                if (candidate instanceof String role
                        && APPLICATION_ROLES.contains(role)) {
                    result.add(
                            new SimpleGrantedAuthority("ROLE_" + role)
                    );
                }
            }
        }

        return result;
    }
}