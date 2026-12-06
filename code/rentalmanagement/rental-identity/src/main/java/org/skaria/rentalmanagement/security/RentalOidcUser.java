package org.skaria.rentalmanagement.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;

import java.io.Serial;
import java.util.Collection;
import java.util.UUID;

/**
 * The authenticated principal stored in the HTTP session.
 *
 * <p>Extends Spring's {@link DefaultOidcUser} (so ID-token claims, userinfo and
 * OIDC logout keep working) and adds the local {@code app_user.id}. Must stay
 * {@link java.io.Serializable} because it lives in the session, including
 * Spring Session JDBC if you add it later.</p>
 */
@Slf4j
public class RentalOidcUser extends DefaultOidcUser {

    @Serial
    private static final long serialVersionUID = 1L;

    private final UUID appUserId;

    public RentalOidcUser(UUID appUserId,
                          Collection<? extends GrantedAuthority> authorities,
                          OidcIdToken idToken,
                          OidcUserInfo userInfo) {
        // "sub" is the name attribute: stable, unlike preferred_username
        super(authorities, idToken, userInfo, "sub");
        log.info("idToken....subject...{}.....claims...{}....audience ...{}...isssuer....{}", idToken.getSubject(), idToken.getClaims(), idToken.getAudience(), idToken.getIssuer());
        log.info("userInfo....subject...{}.....claims...{}....username ...{}...", userInfo.getSubject(), userInfo.getClaims(), userInfo.getPreferredUsername());
        this.appUserId = appUserId;
    }

    public UUID getAppUserId() {
        return appUserId;
    }

    /** Best available human-readable name from the token claims. */
    public String displayName() {
        String name = getFullName();
        if (name == null || name.isBlank()) {
            name = getPreferredUsername();
        }
        return (name == null || name.isBlank()) ? getEmail() : name;
    }
}
