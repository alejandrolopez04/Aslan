package co.edu.udea.aslan.tablero.dominio;

import java.time.LocalDate;

public record ActividadDiaria(LocalDate dia, int minutos, int sesiones, int pausas, Integer concentracion) {
}
