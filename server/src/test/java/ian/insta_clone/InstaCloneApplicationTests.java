package ian.insta_clone;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers
class InstaCloneApplicationTests {

  @Container static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17");

  @DynamicPropertySource
  static void configureProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
    registry.add(
        "jwt.secret", () -> "test-secret-key-that-is-at-least-256-bits-long-for-hmac-sha256");
    registry.add("jwt.expiration-ms", () -> "86400000");
    registry.add("r2.endpoint", () -> "http://localhost:4566");
    registry.add("r2.access-key", () -> "test");
    registry.add("r2.secret-key", () -> "test");
    registry.add("r2.bucket", () -> "test-bucket");
    registry.add("r2.public-url", () -> "http://localhost:4566/test-bucket");
    registry.add("r2.presigned-url-expiration", () -> "600");
  }

  @Test
  void contextLoads() {}
}
