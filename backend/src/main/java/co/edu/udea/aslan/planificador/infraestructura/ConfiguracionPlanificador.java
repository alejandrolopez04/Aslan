package co.edu.udea.aslan.planificador.infraestructura;

import co.edu.udea.aslan.planificador.dominio.AlgoritmoSM2;
import co.edu.udea.aslan.planificador.dominio.GeneradorPlan;
import co.edu.udea.aslan.planificador.dominio.IAlgoritmoRepaso;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ConfiguracionPlanificador {

    @Bean
    IAlgoritmoRepaso algoritmoRepaso() {
        return new AlgoritmoSM2();
    }

    @Bean
    GeneradorPlan generadorPlan() {
        return new GeneradorPlan();
    }
}
