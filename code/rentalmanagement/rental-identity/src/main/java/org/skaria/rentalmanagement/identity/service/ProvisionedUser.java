package org.skaria.rentalmanagement.identity.service;

import java.util.UUID;

/**
 * Result of a JIT upsert: the local id and whether the account is enabled locally.
 */
public record ProvisionedUser(UUID id, boolean active) {
}
