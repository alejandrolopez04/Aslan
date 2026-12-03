package co.edu.udea.aslan.planificador.dominio;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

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
}
