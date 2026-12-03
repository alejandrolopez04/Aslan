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
    void hu14EditarMateriaCambiaNombreColorEIcono() {
        materia.editar("  Física II ", "red", "book");

        assertThat(materia.getNombre()).isEqualTo("Física II");
        assertThat(materia.getColor()).isEqualTo("red");
        assertThat(materia.getIcono()).isEqualTo("book");
    }

    @Test
    void hu14EditarConNombreVacioNoSePermite() {
        assertThatThrownBy(() -> materia.editar(" ", "red", "book"))
                .isInstanceOf(NombreObligatorioException.class);
        assertThat(materia.getNombre()).isEqualTo("Física");
    }

    @Test
    void hu14ArchivarConservaLosTemasYReactivarLaDevuelve() {
        materia.agregarTema(Tema.nuevo("Óptica", EstadoTema.COMPLETADO, Prioridad.ALTA, null, ""));

        materia.archivar();
        assertThat(materia.isArchivada()).isTrue();
        assertThat(materia.getTemas()).hasSize(1);
        assertThat(materia.calcularProgreso()).isEqualTo(1.0);

        materia.reactivar();
        assertThat(materia.isArchivada()).isFalse();
    }

    @Test
    void hu15AdvierteAntesDeEliminarUnaMateriaConTemasPendientes() {
        materia.agregarTema(Tema.nuevo("Óptica", EstadoTema.PENDIENTE, Prioridad.ALTA, null, ""));
        materia.agregarTema(Tema.nuevo("Ondas", EstadoTema.EN_PROGRESO, Prioridad.ALTA, null, ""));
        materia.agregarTema(Tema.nuevo("Cinemática", EstadoTema.COMPLETADO, Prioridad.ALTA, null, ""));

        assertThatThrownBy(() -> materia.verificarEliminacion(false))
                .isInstanceOf(EliminacionRequiereConfirmacionException.class)
                .hasMessageContaining("2 temas pendientes")
                .hasMessageContaining("también se eliminarán");
    }

    @Test
    void hu15SinTemasPendientesOConfirmadaPuedeEliminarse() {
        materia.verificarEliminacion(false);
        materia.agregarTema(Tema.nuevo("Óptica", EstadoTema.PENDIENTE, Prioridad.ALTA, null, ""));
        materia.verificarEliminacion(true);
    }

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

    @Test
    void hu19CuentaTemasVencidosYEnRiesgo() {
        materia.agregarTema(Tema.nuevo("Vencido", EstadoTema.PENDIENTE, Prioridad.ALTA, HOY.minusDays(1), ""));
        materia.agregarTema(Tema.nuevo("En riesgo", EstadoTema.EN_PROGRESO, Prioridad.ALTA, HOY.plusDays(3), ""));
        materia.agregarTema(Tema.nuevo("Lejano", EstadoTema.PENDIENTE, Prioridad.ALTA, HOY.plusDays(30), ""));
        materia.agregarTema(Tema.nuevo("Hecho", EstadoTema.COMPLETADO, Prioridad.ALTA, HOY.minusDays(5), ""));

        assertThat(materia.contarVencidos(HOY)).isEqualTo(1);
        assertThat(materia.contarEnRiesgo(HOY)).isEqualTo(1);
    }

    @Test
    void hu19ProgresoSeRecalculaAlCompletarUnTema() {
        Tema tema = Tema.nuevo("Óptica", EstadoTema.PENDIENTE, Prioridad.ALTA, null, "");
        materia.agregarTema(tema);
        materia.agregarTema(Tema.nuevo("Ondas", EstadoTema.PENDIENTE, Prioridad.ALTA, null, ""));

        materia.tema(tema.getId()).cambiarEstado(EstadoTema.COMPLETADO);

        assertThat(materia.calcularProgreso()).isEqualTo(0.5);
    }

    @Test
    void hu32MateriaCriticaConAvanceBajoYAlMenosDosTemas() {
        materia.agregarTema(Tema.nuevo("Óptica", EstadoTema.PENDIENTE, Prioridad.ALTA, null, ""));
        assertThat(materia.estaEnEstadoCritico()).isFalse();

        materia.agregarTema(Tema.nuevo("Ondas", EstadoTema.PENDIENTE, Prioridad.ALTA, null, ""));
        materia.agregarTema(Tema.nuevo("Calor", EstadoTema.COMPLETADO, Prioridad.ALTA, null, ""));
        assertThat(materia.estaEnEstadoCritico()).isTrue();

        materia.agregarTema(Tema.nuevo("Luz", EstadoTema.COMPLETADO, Prioridad.ALTA, null, ""));
        assertThat(materia.estaEnEstadoCritico()).isFalse();
    }
}
