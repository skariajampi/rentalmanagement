package org.skaria.rentalmanagement.identity.web;

import java.util.List;
import java.util.UUID;

/**
 * Body of {@code GET /api/me}.
 *
 * @param roles the user's effective roles after the hierarchy is applied, without the
 *              {@code ROLE_} prefix, e.g. an ADMIN gets [ADMIN, LANDLORD, FAMILY_VIEWER].
 *              The UI uses this only to show/hide controls; the API enforces access itself.
 */
public record MeResponse(UUID id, String displayName, String email, List<String> roles) {
}
