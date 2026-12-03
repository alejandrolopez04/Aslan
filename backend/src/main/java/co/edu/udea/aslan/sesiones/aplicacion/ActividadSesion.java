package co.edu.udea.aslan.sesiones.aplicacion;

import java.time.LocalDate;

public record ActividadSesion(LocalDate dia, int minutos, int pausas, int concentracion, boolean completada) {
}
