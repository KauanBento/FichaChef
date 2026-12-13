package br.com.fichachef.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class FichachefApiApplicationTests {

    @Test
    void contextLoads() {
        // Valida a subida completa do Spring Boot, execução das migrations V1 e V2 do Flyway
        // e a validação do schema pelo Hibernate (ddl-auto=validate)
    }
}
