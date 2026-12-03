package co.edu.udea.aslan.planificador.api;

import co.edu.udea.aslan.planificador.aplicacion.CambioSesionPlan;
import co.edu.udea.aslan.planificador.dominio.EstadoSesionPlan;

import java.time.LocalDate;
import java.time.LocalTime;

public record SolicitudSesionPlanDto(EstadoSesionPlan estado, LocalDate fecha, LocalTime hora) {

    CambioSesionPlan aCambio() {
        return new CambioSesionPlan(estado, fecha, hora);
    }
}
