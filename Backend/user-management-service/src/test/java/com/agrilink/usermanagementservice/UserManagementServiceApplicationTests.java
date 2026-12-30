package com.agrilink.usermanagementservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "spring.config.import=",
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:ms1test;DB_CLOSE_DELAY=-1",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:8081/realms/agrilink/protocol/openid-connect/certs",
        "keycloak.admin.base-url=http://localhost:8081",
        "keycloak.admin.realm=agrilink",
        "keycloak.admin.client-id=test-client",
        "keycloak.admin.client-secret=test-secret"
})
class UserManagementServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
