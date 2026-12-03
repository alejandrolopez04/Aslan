package co.edu.udea.aslan.materias.dominio;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GestionMateriaTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 2);

    private final Materia materia = Materia.crear(UUID.randomUUID(), "Física", "blue", "science");

    @Test
    void hu18EliminarTemaActualizaElProgreso() {
        Tema pendiente = Tema.nuevo("Óptica", EstadoTema.PENDIENTE, Prioridad.ALTA, null, "");
        materia.agregarTema(pendiente);
        materia.agregarTema(Tema.nuevo("Ondas", EstadoTema.COMPLETADO, Prioridad.ALTA, null, ""));
        assertThat(materia.calcularProgreso()).isEqualTo(0.5);

        materia.eliminarTema(pendiente.getId());

        assertThat(materia.getTemas()).extracting(Tema::getNombre).containsExactly("Ondas");
        assertThat(materia.calcularProgreso()).isEqualTo(1.0);
    }

    @Test
    void hu18EliminarTemaInexistenteFalla() {
        assertThatThrownBy(() -> materia.eliminarTema(UUID.randomUUID()))
                .isInstanceOf(TemaNoEncontradoException.class);
    }
}
