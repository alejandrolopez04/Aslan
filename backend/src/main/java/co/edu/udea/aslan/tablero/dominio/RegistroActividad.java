package co.edu.udea.aslan.tablero.dominio;

import java.time.LocalDate;

public record RegistroActividad(LocalDate dia, int minutos, int pausas, int concentracion) {
}
