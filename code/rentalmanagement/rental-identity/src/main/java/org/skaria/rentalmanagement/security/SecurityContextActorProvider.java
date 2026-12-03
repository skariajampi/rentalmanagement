package org.skaria.rentalmanagement.security;

import org.skaria.rentalmanagement.shared.identity.CurrentActorProvider;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;

import java.util.UUID;

import static org.skaria.rentalmanagement.shared.identity.CurrentActorProvider.SYSTEM_ACTOR_ID;

/**
 * {@link CurrentActorProvider} backed by the Spring Security context.
 *
 * <ul>
 *   <li>Logged-in web user → their {@code app_user.id}.</li>
 *   <li>No web request and no user (scheduler, startup, background job) → system actor.</li>
 *   <li>Web request without a user → {@link IllegalStateException}. The filter chain
 *       should have rejected it with 401 already; silently attributing a web write to
 *       the system actor would hide a security misconfiguration.</li>
 * </ul>
 */
@Component
public class SecurityContextActorProvider implements CurrentActorProvider {

    @Override
    public UUID currentActorId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            if (auth.getPrincipal() instanceof RentalOidcUser user) {
                return user.getAppUserId();
            }
            throw new IllegalStateException(
                    "Unsupported principal type: " + auth.getPrincipal().getClass().getName());
        }

        if (RequestContextHolder.getRequestAttributes() != null) {
            throw new IllegalStateException("No authenticated user in a web request");
        }
        return SYSTEM_ACTOR_ID;
    }
}
