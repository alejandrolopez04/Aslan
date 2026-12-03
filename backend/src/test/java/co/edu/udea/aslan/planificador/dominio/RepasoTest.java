package co.edu.udea.aslan.planificador.dominio;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RepasoTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 2);

    private final AlgoritmoSM2 algoritmo = new AlgoritmoSM2();
    private final Repaso primero = Repaso.programarPrimero(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
            HOY, algoritmo);

    @Test
    void elPrimerRepasoSeProgramaConElIntervaloInicial() {
        assertThat(primero.getFechaProgramada()).isEqualTo(HOY.plusDays(1));
        assertThat(primero.getIntervalo()).isEqualTo(algoritmo.inicial());
        assertThat(primero.getEstado()).isEqualTo(EstadoRepaso.PROGRAMADO);
    }

    @Test
    void calificarRegistraLaNotaYProgramaElSiguiente() {
        Repaso siguiente = primero.calificar(4, HOY.plusDays(1), algoritmo);

        assertThat(primero.getEstado()).isEqualTo(EstadoRepaso.COMPLETADO);
        assertThat(primero.getCalificacion()).contains(4);
        assertThat(primero.getFechaRealizacion()).contains(HOY.plusDays(1));
        assertThat(siguiente.getTemaId()).isEqualTo(primero.getTemaId());
        assertThat(siguiente.getFechaProgramada()).isEqualTo(HOY.plusDays(7));
        assertThat(siguiente.estaPendiente()).isTrue();
    }

    @Test
    void unaCalificacionBajaAcortaElSiguienteIntervalo() {
        Repaso avanzado = new Repaso(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                HOY, new IntervaloRepaso(16, 2.7, 3), EstadoRepaso.PROGRAMADO, null, null);

        Repaso siguiente = avanzado.calificar(2, HOY, algoritmo);

        assertThat(siguiente.getIntervalo().dias()).isLessThan(16).isEqualTo(1);
        assertThat(siguiente.getFechaProgramada()).isEqualTo(HOY.plusDays(1));
    }

    @Test
    void laCalificacionDebeEstarEntreUnoYCinco() {
        assertThatThrownBy(() -> primero.calificar(6, HOY, algoritmo))
                .isInstanceOf(CalificacionInvalidaException.class)
                .hasMessage("Selecciona una calificación entre 1 y 5.");
        assertThatThrownBy(() -> primero.calificar(0, HOY, algoritmo))
                .isInstanceOf(CalificacionInvalidaException.class);
        assertThat(primero.estaPendiente()).isTrue();
    }

    @Test
    void unRepasoCalificadoNoSePuedeCalificarDeNuevo() {
        primero.calificar(5, HOY, algoritmo);

        assertThatThrownBy(() -> primero.calificar(5, HOY, algoritmo))
                .isInstanceOf(RepasoYaCalificadoException.class);
        assertThatThrownBy(primero::dejarSinCalificar).isInstanceOf(RepasoYaCalificadoException.class);
    }

    @Test
    void sinCalificarMantieneElIntervaloYQuedaPendiente() {
        primero.dejarSinCalificar();

        assertThat(primero.getEstado()).isEqualTo(EstadoRepaso.PENDIENTE_CALIFICAR);
        assertThat(primero.getIntervalo()).isEqualTo(algoritmo.inicial());
        assertThat(primero.getFechaProgramada()).isEqualTo(HOY.plusDays(1));
        assertThat(primero.estaPendiente()).isTrue();
    }

    @Test
    void venceHastaSoloConsideraRepasosPendientes() {
        assertThat(primero.venceHasta(HOY)).isFalse();
        assertThat(primero.venceHasta(HOY.plusDays(1))).isTrue();

        primero.calificar(5, HOY.plusDays(1), algoritmo);

        assertThat(primero.venceHasta(HOY.plusDays(1))).isFalse();
    }
}
