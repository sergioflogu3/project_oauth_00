package com.univ_siglo_xx.auth_server;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
class AuthorizationServiceRoundTripTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:17-alpine");

    @org.springframework.test.context.DynamicPropertySource
    static void datasourceProperties(org.springframework.test.context.DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private OAuth2AuthorizationService authorizationService;

    @Autowired
    private RegisteredClientRepository registeredClientRepository;

    @Test
    void unaAutorizacionGuardadaDebeLeerseIdenticaDesdePostgres() {
        // 1. Registramos un cliente de prueba, exactamente como haría ClientSeeder.
        RegisteredClient client = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId("test-client-" + UUID.randomUUID())
                .clientSecret("secret")
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .scope("api.read")
                .build();
        registeredClientRepository.save(client);

        // 2. Construimos una OAuth2Authorization "a mano", como si el flujo
        //    hubiese terminado con un access token emitido.
        OAuth2Authorization authorization = OAuth2Authorization.withRegisteredClient(client)
                .principalName(client.getClientId())
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .token(new OAuth2AccessToken(
                        OAuth2AccessToken.TokenType.BEARER,
                        "valor-de-prueba-del-token",
                        Instant.now(),
                        Instant.now().plus(5, ChronoUnit.MINUTES)))
                .build();

        // 3. Guardamos -> serializa con nuestro ObjectMapper aislado y escribe bytea.
        authorizationService.save(authorization);

        // 4. Releemos DESDE CERO -> deserializa el bytea de vuelta a objetos Java.
        OAuth2Authorization recuperada =
                authorizationService.findById(authorization.getId());

        // 5. Si esto pasa, Jackson 3 en el resto de la app NO rompió
        //    la serialización interna del Authorization Server.
        assertThat(recuperada).isNotNull();
        assertThat(recuperada.getAccessToken()).isNotNull();
        assertThat(recuperada.getAccessToken().getToken().getTokenValue())
                .isEqualTo("valor-de-prueba-del-token");
        assertThat(recuperada.getPrincipalName()).isEqualTo(client.getClientId());
    }
}