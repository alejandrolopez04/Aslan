package co.edu.udea.aslan.planificador.aplicacion;

import co.edu.udea.aslan.materias.aplicacion.IConsultaCatalogo;
import co.edu.udea.aslan.materias.aplicacion.TemaResumen;
import co.edu.udea.aslan.planificador.dominio.AlgoritmoSM2;
import co.edu.udea.aslan.planificador.dominio.EstadoRepaso;
import co.edu.udea.aslan.planificador.dominio.IRepasoRepositorio;
import co.edu.udea.aslan.planificador.dominio.IntervaloRepaso;
import co.edu.udea.aslan.planificador.dominio.Repaso;
import co.edu.udea.aslan.planificador.dominio.RepasoNoEncontradoException;
import co.edu.udea.aslan.shared.dominio.EventoTemaCompletado;
import co.edu.udea.aslan.shared.dominio.EventoTemaEliminado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ServicioRepasosTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 2);

    private final UUID estudiante = UUID.randomUUID();
    private final UUID materia = UUID.randomUUID();
    private final UUID tema = UUID.randomUUID();

    @Mock
    private IRepasoRepositorio repasos;

    @Mock
    private IConsultaCatalogo catalogo;

    private ServicioRepasos servicio;

    @BeforeEach
    void preparar() {
        servicio = new ServicioRepasos(repasos, new AlgoritmoSM2(), catalogo,
                Clock.fixed(Instant.parse("2026-12-02T15:00:00Z"), ZoneOffset.UTC));
        when(catalogo.listarTemas(estudiante)).thenReturn(List.of(new TemaResumen(materia, "Física", false, tema,
                "Óptica", "COMPLETADO", "ALTA", null)));
    }

    @Test
    void alCompletarUnTemaPorPrimeraVezProgramaElPrimerRepaso() {
        when(repasos.existeParaTema(tema)).thenReturn(false);

        servicio.alCompletarTema(new EventoTemaCompletado(estudiante, materia, tema));

        ArgumentCaptor<Repaso> captor = ArgumentCaptor.forClass(Repaso.class);
        verify(repasos).guardar(captor.capture());
        assertThat(captor.getValue().getFechaProgramada()).isEqualTo(HOY.plusDays(1));
        assertThat(captor.getValue().getIntervalo()).isEqualTo(new IntervaloRepaso(1, 2.5, 1));
    }

    @Test
    void siElTemaYaTeniaRepasosNoProgramaOtroPrimero() {
        when(repasos.existeParaTema(tema)).thenReturn(true);

        servicio.alCompletarTema(new EventoTemaCompletado(estudiante, materia, tema));

        verify(repasos, never()).guardar(any());
    }

    @Test
    void calificarRegistraLaNotaYProgramaElSiguienteSegunElFactor() {
        Repaso repaso = repaso(new IntervaloRepaso(6, 2.6, 2));
        when(repasos.buscarPorId(repaso.getId())).thenReturn(Optional.of(repaso));

        ResultadoCalificacion resultado = servicio.calificar(estudiante, repaso.getId(), 5);

        assertThat(resultado.completado().repaso().getCalificacion()).contains(5);
        assertThat(resultado.siguiente().repaso().getIntervalo()).isEqualTo(new IntervaloRepaso(16, 2.7, 3));
        assertThat(resultado.siguiente().repaso().getFechaProgramada()).isEqualTo(HOY.plusDays(16));
        assertThat(resultado.siguiente().materia()).isEqualTo("Física");
        assertThat(resultado.siguiente().tema()).isEqualTo("Óptica");
        verify(repasos).guardar(repaso);
        verify(repasos).guardar(resultado.siguiente().repaso());
    }

    @Test
    void calificacionBajaAcortaElSiguienteIntervalo() {
        Repaso repaso = repaso(new IntervaloRepaso(16, 2.7, 3));
        when(repasos.buscarPorId(repaso.getId())).thenReturn(Optional.of(repaso));

        ResultadoCalificacion resultado = servicio.calificar(estudiante, repaso.getId(), 1);

        assertThat(resultado.siguiente().repaso().getFechaProgramada()).isEqualTo(HOY.plusDays(1));
    }

    @Test
    void repasoSinCalificarMantieneElIntervaloYQuedaPendiente() {
        Repaso repaso = repaso(new IntervaloRepaso(6, 2.6, 2));
        when(repasos.buscarPorId(repaso.getId())).thenReturn(Optional.of(repaso));

        RepasoConsultado consultado = servicio.dejarSinCalificar(estudiante, repaso.getId());

        assertThat(consultado.repaso().getEstado()).isEqualTo(EstadoRepaso.PENDIENTE_CALIFICAR);
        assertThat(consultado.repaso().getIntervalo()).isEqualTo(new IntervaloRepaso(6, 2.6, 2));
        verify(repasos).guardar(repaso);
    }

    @Test
    void elRepasoDeOtroEstudianteNoSeEncuentra() {
        Repaso repaso = repaso(new IntervaloRepaso(1, 2.5, 1));
        when(repasos.buscarPorId(repaso.getId())).thenReturn(Optional.of(repaso));

        assertThatThrownBy(() -> servicio.calificar(UUID.randomUUID(), repaso.getId(), 4))
                .isInstanceOf(RepasoNoEncontradoException.class);
    }

    @Test
    void alEliminarElTemaCancelaSusRepasosPendientes() {
        Repaso pendiente = repaso(new IntervaloRepaso(6, 2.6, 2));
        Repaso realizado = repaso(new IntervaloRepaso(1, 2.5, 1));
        realizado.calificar(4, HOY, new AlgoritmoSM2());
        when(repasos.listarPorTema(tema)).thenReturn(List.of(pendiente, realizado));

        servicio.alEliminarTema(new EventoTemaEliminado(estudiante, tema));

        verify(repasos).eliminar(pendiente.getId());
        verify(repasos, never()).eliminar(realizado.getId());
    }

    @Test
    void listarOrdenaPorFechaYUsaNombresDelCatalogo() {
        Repaso tarde = new Repaso(UUID.randomUUID(), estudiante, materia, UUID.randomUUID(), HOY.plusDays(5),
                new IntervaloRepaso(1, 2.5, 1), EstadoRepaso.PROGRAMADO, null, null);
        Repaso pronto = repaso(new IntervaloRepaso(1, 2.5, 1));
        when(repasos.listarPorEstudiante(estudiante)).thenReturn(List.of(tarde, pronto));

        List<RepasoConsultado> lista = servicio.listar(estudiante);

        assertThat(lista).extracting(RepasoConsultado::repaso).containsExactly(pronto, tarde);
        assertThat(lista).extracting(RepasoConsultado::tema).containsExactly("Óptica", "Tema eliminado");
    }

    private Repaso repaso(IntervaloRepaso intervalo) {
        return new Repaso(UUID.randomUUID(), estudiante, materia, tema, HOY, intervalo, EstadoRepaso.PROGRAMADO,
                null, null);
    }
}
