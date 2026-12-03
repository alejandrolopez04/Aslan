package co.edu.udea.aslan.materias.aplicacion;

import co.edu.udea.aslan.materias.dominio.EstadoTema;
import co.edu.udea.aslan.materias.dominio.IMateriaRepositorio;
import co.edu.udea.aslan.materias.dominio.Materia;
import co.edu.udea.aslan.materias.dominio.MateriaNoEncontradaException;
import co.edu.udea.aslan.materias.dominio.Prioridad;
import co.edu.udea.aslan.materias.dominio.Tema;
import co.edu.udea.aslan.materias.dominio.TemaNoEncontradoException;
import co.edu.udea.aslan.shared.aplicacion.IPublicadorEventos;
import co.edu.udea.aslan.shared.dominio.EventoTemaCompletado;
import co.edu.udea.aslan.shared.dominio.EventoTemaEliminado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServicioTemasTest {

    private final UUID estudiante = UUID.randomUUID();

    @Mock
    private IMateriaRepositorio materias;

    @Mock
    private IPublicadorEventos publicador;

    private ServicioTemas servicio;

    @BeforeEach
    void preparar() {
        servicio = new ServicioTemas(materias, publicador);
    }

    @Test
    void crearTemaLoAgregaALaMateria() {
        Materia materia = Materia.crear(estudiante, "Física", "blue", "science");
        when(materias.buscarPorId(materia.getId())).thenReturn(Optional.of(materia));
        LocalDate limite = LocalDate.of(2026, 12, 1);

        Tema tema = servicio.crearTema(estudiante, materia.getId(),
                new DatosTema("Cinemática", EstadoTema.EN_PROGRESO, Prioridad.ALTA, limite, "notas"));

        assertThat(materia.getTemas()).containsExactly(tema);
        assertThat(tema.getFechaLimite()).contains(limite);
        verify(materias).guardar(materia);
    }

    @Test
    void crearTemaEnMateriaDeOtroEstudianteNoLaEncuentra() {
        Materia ajena = Materia.crear(UUID.randomUUID(), "Física", "blue", "science");
        when(materias.buscarPorId(ajena.getId())).thenReturn(Optional.of(ajena));

        assertThatThrownBy(() -> servicio.crearTema(estudiante, ajena.getId(),
                new DatosTema("Cinemática", null, null, null, null)))
                .isInstanceOf(MateriaNoEncontradaException.class);
    }

    @Test
    void buscarTemaDevuelveLosDatosParaOtrosModulos() {
        Materia materia = Materia.crear(estudiante, "Física", "blue", "science");
        Tema tema = Tema.nuevo("Óptica", EstadoTema.PENDIENTE, Prioridad.BAJA, null, "");
        materia.agregarTema(tema);
        when(materias.buscarPorId(materia.getId())).thenReturn(Optional.of(materia));

        assertThat(servicio.buscarTema(estudiante, materia.getId(), tema.getId()))
                .contains(new TemaConsultado(materia.getId(), "Física", tema.getId(), "Óptica", "BAJA"));
        assertThat(servicio.buscarTema(UUID.randomUUID(), materia.getId(), tema.getId())).isEmpty();
    }

    @Test
    void hu17EditarTemaGuardaEstadoPrioridadFechaYNotas() {
        Tema tema = temaExistente(EstadoTema.PENDIENTE);
        LocalDate limite = LocalDate.of(2026, 12, 20);

        Tema editado = servicio.editarTema(estudiante, tema.getId(),
                new DatosTema("Óptica", EstadoTema.EN_PROGRESO, Prioridad.ALTA, limite, "Lentes"));

        assertThat(editado.getEstado()).isEqualTo(EstadoTema.EN_PROGRESO);
        assertThat(editado.getPrioridad()).isEqualTo(Prioridad.ALTA);
        assertThat(editado.getFechaLimite()).contains(limite);
        assertThat(editado.getNotas()).isEqualTo("Lentes");
        verify(materias).guardar(any());
        verifyNoInteractions(publicador);
    }

    @Test
    void hu17Y27CompletarUnTemaPublicaElEventoParaProgramarRepasos() {
        Tema tema = temaExistente(EstadoTema.PENDIENTE);

        servicio.cambiarEstadoTema(estudiante, tema.getId(), EstadoTema.COMPLETADO);

        verify(publicador).publicar(any(EventoTemaCompletado.class));
    }

    @Test
    void hu27UnTemaYaCompletadoNoVuelveAPublicarElEvento() {
        Tema tema = temaExistente(EstadoTema.COMPLETADO);

        servicio.cambiarEstadoTema(estudiante, tema.getId(), EstadoTema.COMPLETADO);

        verifyNoInteractions(publicador);
    }

    @Test
    void hu17NoSePuedeEditarElTemaDeOtroEstudiante() {
        Materia ajena = Materia.crear(UUID.randomUUID(), "Física", "blue", "science");
        Tema tema = Tema.nuevo("Óptica", EstadoTema.PENDIENTE, Prioridad.BAJA, null, "");
        ajena.agregarTema(tema);
        when(materias.buscarPorTema(tema.getId())).thenReturn(Optional.of(ajena));

        assertThatThrownBy(() -> servicio.cambiarEstadoTema(estudiante, tema.getId(), EstadoTema.COMPLETADO))
                .isInstanceOf(TemaNoEncontradoException.class);
        verify(materias, never()).guardar(any());
    }

    @Test
    void hu18EliminarTemaLoQuitaYPublicaElEventoParaCancelarRepasos() {
        Tema tema = temaExistente(EstadoTema.PENDIENTE);

        servicio.eliminarTema(estudiante, tema.getId());

        verify(materias).guardar(any());
        verify(publicador).publicar(new EventoTemaEliminado(estudiante, tema.getId()));
    }

    @Test
    void listarTemasIncluyeDatosParaElPlanificador() {
        Materia materia = Materia.crear(estudiante, "Física", "blue", "science");
        LocalDate limite = LocalDate.of(2026, 12, 20);
        Tema tema = Tema.nuevo("Óptica", EstadoTema.EN_PROGRESO, Prioridad.ALTA, limite, "");
        materia.agregarTema(tema);
        when(materias.listarPorEstudiante(estudiante)).thenReturn(List.of(materia));

        assertThat(servicio.listarTemas(estudiante)).containsExactly(new TemaResumen(materia.getId(), "Física",
                false, tema.getId(), "Óptica", "EN_PROGRESO", "ALTA", limite));
    }

    private Tema temaExistente(EstadoTema estado) {
        Materia materia = Materia.crear(estudiante, "Física", "blue", "science");
        Tema tema = Tema.nuevo("Óptica", estado, Prioridad.MEDIA, null, "");
        materia.agregarTema(tema);
        when(materias.buscarPorTema(tema.getId())).thenReturn(Optional.of(materia));
        return tema;
    }
}
