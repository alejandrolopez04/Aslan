package co.edu.udea.aslan;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * PostgreSQL 16 embebido para desarrollo. Los datos se guardan en ~/.aslan/postgres y se conservan
 * entre ejecuciones. Escucha en localhost:5432 (base postgres, usuario postgres, sin contraseña).
 */
@TestConfiguration(proxyBeanMethods = false)
class BaseDatosLocal {

    private static final int PUERTO = 5432;
    private static final Path DATOS = Path.of(System.getProperty("user.home"), ".aslan", "postgres");

    @Bean(destroyMethod = "close")
    EmbeddedPostgres postgresEmbebido() throws IOException {
        Files.createDirectories(DATOS);
        return EmbeddedPostgres.builder()
                .setPort(PUERTO)
                .setDataDirectory(DATOS)
                .setCleanDataDirectory(false)
                .start();
    }

    @Bean
    DataSource dataSource(EmbeddedPostgres postgres) {
        return postgres.getPostgresDatabase();
    }
}
