package com.playmotech.ghostcoach;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=none",
        "gemini.api-key=test-key",
        "jwt.secret=test-secret-that-is-long-enough-32chars",
        "storage.upload-dir=./test-uploads"
})
class GhostCoachApplicationTests {

    @Test
    void contextLoads() {
    }
}
