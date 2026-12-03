package co.edu.udea.aslan.materias.dominio;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GestionTemaTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 2);

    @ParameterizedTest
    @EnumSource(value = EstadoTema.class, names = {"EN_PROGRESO", "COMPLETADO"})
    void hu17CambiarEstadoDeUnTemaPendiente(EstadoTema nuevo) {
        Tema tema = Tema.nuevo("Óptica", EstadoTema.PENDIENTE, Prioridad.MEDIA, null, "");

        tema.cambiarEstado(nuevo);

        assertThat(tema.getEstado()).isEqualTo(nuevo);
    }

    @Test
    void hu17EditarPrioridadFechaYNotas() {
        Tema tema = Tema.nuevo("Óptica", EstadoTema.PENDIENTE, Prioridad.MEDIA, HOY, "");

        tema.actualizar("Óptica geométrica", null, Prioridad.ALTA, null, "Repasar lentes");

        assertThat(tema.getNombre()).isEqualTo("Óptica geométrica");
        assertThat(tema.getEstado()).isEqualTo(EstadoTema.PENDIENTE);
        assertThat(tema.getPrioridad()).isEqualTo(Prioridad.ALTA);
        assertThat(tema.getFechaLimite()).isEmpty();
        assertThat(tema.getNotas()).isEqualTo("Repasar lentes");
    }

    @Test
    void hu17EditarSinNombreNoSePermite() {
        Tema tema = Tema.nuevo("Óptica", EstadoTema.PENDIENTE, Prioridad.MEDIA, null, "");

        assertThatThrownBy(() -> tema.actualizar("", EstadoTema.PENDIENTE, Prioridad.MEDIA, null, ""))
                .isInstanceOf(NombreObligatorioException.class)
                .hasMessage("Ingresa un nombre para el tema.");
    }

    @Test
    void hu17FechaLimiteVencidaSeMarcaComoVencido() {
        Tema tema = Tema.nuevo("Óptica", EstadoTema.EN_PROGRESO, Prioridad.MEDIA, HOY.minusDays(1), "");

        assertThat(tema.estaVencido(HOY)).isTrue();
        tema.cambiarEstado(EstadoTema.COMPLETADO);
        assertThat(tema.estaVencido(HOY)).isFalse();
    }

    @Test
    void hu19TemaConFechaProximaYNoCompletadoEstaEnRiesgo() {
        assertThat(Tema.nuevo("a", EstadoTema.PENDIENTE, null, HOY, "").estaEnRiesgo(HOY)).isTrue();
        assertThat(Tema.nuevo("b", EstadoTema.PENDIENTE, null, HOY.plusDays(7), "").estaEnRiesgo(HOY)).isTrue();
        assertThat(Tema.nuevo("c", EstadoTema.PENDIENTE, null, HOY.plusDays(8), "").estaEnRiesgo(HOY)).isFalse();
        assertThat(Tema.nuevo("d", EstadoTema.PENDIENTE, null, HOY.minusDays(1), "").estaEnRiesgo(HOY)).isFalse();
        assertThat(Tema.nuevo("e", EstadoTema.COMPLETADO, null, HOY.plusDays(2), "").estaEnRiesgo(HOY)).isFalse();
        assertThat(Tema.nuevo("f", EstadoTema.PENDIENTE, null, null, "").estaEnRiesgo(HOY)).isFalse();
    }
}
