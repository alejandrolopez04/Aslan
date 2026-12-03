package co.edu.udea.aslan.tablero.dominio;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class HistorialActividadTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 2);

    private final HistorialActividad historial = new HistorialActividad(List.of(
            new RegistroActividad(HOY, 25, 0, 100),
            new RegistroActividad(HOY, 25, 2, 70),
            new RegistroActividad(HOY.minusDays(2), 25, 3, 55),
            new RegistroActividad(HOY.minusDays(22), 50, 4, 40)), HOY);

    @Test
    void laTendenciaSemanalPromediaLaConcentracionPorDia() {
        assertThat(historial.tendenciaSemanal())
                .containsExactly(new PuntoTendencia("L", 55), new PuntoTendencia("X", 85));
    }

    @Test
    void laTendenciaMensualPromediaLaConcentracionPorSemana() {
        assertThat(historial.tendenciaMensual())
                .containsExactly(new PuntoTendencia("S1", 40), new PuntoTendencia("S4", 75));
    }

    @Test
    void laActividadDiariaIncluyeLosDiasSinSesiones() {
        List<ActividadDiaria> actividad = historial.actividadDeLosUltimosDias(3);

        assertThat(actividad).containsExactly(
                new ActividadDiaria(HOY.minusDays(2), 25, 1, 3, 55),
                new ActividadDiaria(HOY.minusDays(1), 0, 0, 0, null),
                new ActividadDiaria(HOY, 50, 2, 2, 85));
    }

    @Test
    void sumaLosMinutosDesdeUnaFecha() {
        assertThat(historial.minutosDesde(LocalDate.of(2026, 11, 30))).isEqualTo(75);
    }

    @Test
    void sinSesionesNoHayActividadNiTendencia() {
        HistorialActividad vacio = new HistorialActividad(List.of(), HOY);

        assertThat(vacio.hayActividad()).isFalse();
        assertThat(vacio.tendenciaSemanal()).isEmpty();
        assertThat(vacio.tendenciaMensual()).isEmpty();
        assertThat(historial.hayActividad()).isTrue();
    }
}
