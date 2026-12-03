package co.edu.udea.aslan.planificador.aplicacion;

import co.edu.udea.aslan.planificador.dominio.EstadoSesionPlan;

import java.time.LocalDate;
import java.time.LocalTime;

public record CambioSesionPlan(EstadoSesionPlan estado, LocalDate fecha, LocalTime hora) {

    boolean reprograma() {
        return fecha != null && hora != null;
    }
}
