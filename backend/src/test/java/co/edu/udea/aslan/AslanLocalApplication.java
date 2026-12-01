package co.edu.udea.aslan;

import org.springframework.boot.SpringApplication;

/**
 * Arranca el backend en local con un PostgreSQL embebido, sin Docker ni Postgres instalado.
 * Ejecútalo desde IntelliJ o con {@code ./mvnw spring-boot:test-run}.
 */
public class AslanLocalApplication {

    public static void main(String[] args) {
        SpringApplication.from(AslanApplication::main)
                .with(BaseDatosLocal.class)
                .run(args);
    }
}
