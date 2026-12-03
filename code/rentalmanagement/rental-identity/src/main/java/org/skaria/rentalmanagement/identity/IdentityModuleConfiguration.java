package org.skaria.rentalmanagement.identity;

import org.skaria.rentalmanagement.security.IdentityProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Identity module configuration. Components are picked up by the application's
 * component scan (RentalApplication lives in the root package {@code com.rental}).
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(IdentityProperties.class)
public class IdentityModuleConfiguration {
}
