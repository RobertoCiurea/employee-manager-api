package com.ems.employee_manager_api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//utility class for allowing user using open api docs to log in
//in order to test the endpoints
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME="keycloak";

    @Bean
     public OpenAPI openAPI(
             @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
             String issuerUri
     ) {
        String oidcBase = issuerUri + "/protocol/openid-connect";

        OAuthFlow authorizationCodeFlow = new OAuthFlow()
                .authorizationUrl(oidcBase +"/auth")
                .tokenUrl(oidcBase +"/token")
                .scopes(new Scopes().addString("openid", "OpenID Connect"));

        SecurityScheme keycloakScheme = new SecurityScheme()
                .type(SecurityScheme.Type.OAUTH2)
                .description("Log in through Keycloak with Oauth 2.0")
                .flows(new OAuthFlows().authorizationCode(authorizationCodeFlow));

        return new OpenAPI()
                .info(new Info().title("Employee Manager API")
                        .version("1.0")
                        .description("Minimal API for evaluating RBAC, ownership checks (anti-BOLA) and tamper-evident audit logging")
                    )
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME_NAME, keycloakScheme))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME));


     }
}
