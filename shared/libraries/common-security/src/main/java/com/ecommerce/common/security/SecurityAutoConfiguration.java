package com.ecommerce.common.security;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

/**
 * Auto-configuration that imports the security configuration for OAuth2/JWT with Keycloak.
 */
@AutoConfiguration
@Import(SecurityConfig.class)
public class SecurityAutoConfiguration {
}
