package co.edu.udea.aslan.planificador.aplicacion;

import co.edu.udea.aslan.materias.aplicacion.IConsultaCatalogo;
import co.edu.udea.aslan.materias.aplicacion.TemaResumen;
import co.edu.udea.aslan.planificador.dominio.ContextoPlan;
import co.edu.udea.aslan.planificador.dominio.EstadoRepaso;
import co.edu.udea.aslan.planificador.dominio.EstadoSesionPlan;
import co.edu.udea.aslan.planificador.dominio.GeneradorPlan;
import co.edu.udea.aslan.planificador.dominio.IPlanRepositorio;
import co.edu.udea.aslan.planificador.dominio.IRepasoRepositorio;
import co.edu.udea.aslan.planificador.dominio.IntervaloRepaso;
import co.edu.udea.aslan.planificador.dominio.PlanNoEncontradoException;
import co.edu.udea.aslan.planificador.dominio.PlanSemanal;
import co.edu.udea.aslan.planificador.dominio.Repaso;
import co.edu.udea.aslan.planificador.dominio.SesionPlanificada;
import co.edu.udea.aslan.planificador.dominio.SinTemasParaPlanificarException;
import co.edu.udea.aslan.planificador.dominio.TemaPlanificable;
import co.edu.udea.aslan.planificador.dominio.TipoSesionPlan;
import co.edu.udea.aslan.sesiones.aplicacion.IConsultaHabitosEstudio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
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
class ServicioPlanSemanalTest {

    private static final LocalDate LUNES = LocalDate.of(2026, 11, 30);
    private static final LocalDate MIERCOLES = LocalDate.of(2026, 12, 2);

    private final UUID estudiante = UUID.randomUUID();
    private final UUID materia = UUID.randomUUID();
    private final UUID tema = UUID.randomUUID();

    @Mock
    private IPlanRepositorio planes;

    @Mock
    private IRepasoRepositorio repasos;

    @Mock
    private IConsultaCatalogo catalogo;

    @Mock
    private IConsultaHabitosEstudio habitos;

    @BeforeEach
    void preparar() {
        when(habitos.duracionPomodoroMin(estudiante)).thenReturn(25);
        when(habitos.horaProductiva(estudiante)).thenReturn(Optional.of(LocalTime.of(20, 0)));
        when(catalogo.listarTemas(estudiante)).thenReturn(List.of(
                new TemaResumen(materia, "Física", false, tema, "Óptica", "PENDIENTE", "ALTA", null),
                new TemaResumen(materia, "Física", false, UUID.randomUUID(), "Ondas", "COMPLETADO", "ALTA", null),
                new TemaResumen(UUID.randomUUID(), "Arte", true, UUID.randomUUID(), "Color", "PENDIENTE", "ALTA",
                        null)));
        when(repasos.listarPorEstudiante(estudiante)).thenReturn(List.of());
    }

    @Test
    void elLunesGeneraElPlanAutomaticamenteConLosHorariosProductivos() {
        when(planes.buscarPorSemana(estudiante, LUNES)).thenReturn(Optional.empty());

        PlanConsultado consultado = servicio(LUNES).consultarSemanaActual(estudiante).orElseThrow();

        assertThat(consultado.plan().getSesiones()).singleElement().satisfies(sesion -> {
            assertThat(sesion.getTemaId()).isEqualTo(tema);
            assertThat(sesion.getHora()).isEqualTo(LocalTime.of(20, 0));
        });
        assertThat(consultado.nombres().tema(tema)).isEqualTo("Óptica");
        verify(planes).guardar(consultado.plan());
    }

    @Test
    void otroDiaSinPlanNoGeneraNada() {
        when(planes.buscarPorSemana(estudiante, LUNES)).thenReturn(Optional.empty());

        assertThat(servicio(MIERCOLES).consultarSemanaActual(estudiante)).isEmpty();
        verify(planes, never()).guardar(any());
    }

    @Test
    void unPlanVaciadoNoSeRegeneraElLunes() {
        PlanSemanal vacio = new PlanSemanal(UUID.randomUUID(), estudiante, LUNES, Instant.now(), List.of());
        when(planes.buscarPorSemana(estudiante, LUNES)).thenReturn(Optional.of(vacio));

        assertThat(servicio(LUNES).consultarSemanaActual(estudiante)).isEmpty();
        verify(planes, never()).guardar(any());
    }

    @Test
    void alGenerarIncluyeLosRepasosDeLaSemana() {
        Repaso repaso = new Repaso(UUID.randomUUID(), estudiante, materia, tema, MIERCOLES.plusDays(1),
                new IntervaloRepaso(1, 2.5, 1), EstadoRepaso.PROGRAMADO, null, null);
        when(repasos.listarPorEstudiante(estudiante)).thenReturn(List.of(repaso));
        when(planes.buscarPorSemana(estudiante, LUNES)).thenReturn(Optional.empty());

        PlanConsultado consultado = servicio(MIERCOLES).generarSemanaActual(estudiante);

        assertThat(consultado.plan().getSesiones()).extracting(SesionPlanificada::getTipo)
                .containsExactlyInAnyOrder(TipoSesionPlan.ESTUDIO, TipoSesionPlan.REPASO);
    }

    @Test
    void sinMateriasNiTemasIndicaQueDebeRegistrarlosPrimero() {
        when(catalogo.listarTemas(estudiante)).thenReturn(List.of());

        assertThatThrownBy(() -> servicio(MIERCOLES).generarSemanaActual(estudiante))
                .isInstanceOf(SinTemasParaPlanificarException.class)
                .hasMessage("Primero registra materias y temas pendientes para generar tu plan semanal.");
    }

    @Test
    void regenerarReemplazaElPlanDeLaSemanaConservandoSuId() {
        PlanSemanal anterior = new PlanSemanal(UUID.randomUUID(), estudiante, LUNES, Instant.now(), List.of());
        when(planes.buscarPorSemana(estudiante, LUNES)).thenReturn(Optional.of(anterior));

        PlanConsultado consultado = servicio(MIERCOLES).generarSemanaActual(estudiante);

        assertThat(consultado.plan().getId()).isEqualTo(anterior.getId());
        assertThat(consultado.plan().getSesiones()).isNotEmpty();
    }

    @Test
    void confirmarYReprogramarUnaSesionGuardaElPlan() {
        PlanSemanal plan = planConUnaSesion();
        UUID sesionId = plan.getSesiones().get(0).getId();

        PlanConsultado consultado = servicio(MIERCOLES).actualizarSesion(estudiante, sesionId,
                new CambioSesionPlan(EstadoSesionPlan.PROGRAMADA, MIERCOLES.plusDays(2), LocalTime.of(7, 30)));

        SesionPlanificada sesion = consultado.plan().getSesiones().get(0);
        assertThat(sesion.getEstado()).isEqualTo(EstadoSesionPlan.PROGRAMADA);
        assertThat(sesion.getFecha()).isEqualTo(MIERCOLES.plusDays(2));
        assertThat(sesion.getHora()).isEqualTo(LocalTime.of(7, 30));
        verify(planes).guardar(plan);
    }

    @Test
    void eliminarLaUltimaSesionDejaElPlanVacio() {
        PlanSemanal plan = planConUnaSesion();

        assertThat(servicio(MIERCOLES).eliminarSesion(estudiante, plan.getSesiones().get(0).getId())).isEmpty();
        verify(planes).guardar(plan);
    }

    @Test
    void eliminarElPlanCompletoBorraTodasSusSesiones() {
        PlanSemanal plan = planConUnaSesion();

        servicio(MIERCOLES).eliminarPlan(estudiante);

        assertThat(plan.estaVacio()).isTrue();
        verify(planes).guardar(plan);
    }

    @Test
    void sinPlanNoHayNadaQueEliminar() {
        when(planes.buscarPorSemana(estudiante, LUNES)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio(MIERCOLES).eliminarPlan(estudiante))
                .isInstanceOf(PlanNoEncontradoException.class);
    }

    @Test
    void elResumenComparaLoPlanificadoConLoRealizado() {
        PlanSemanal plan = planConUnaSesion();
        plan.registrarEstudioRealizado(tema, MIERCOLES);

        assertThat(servicio(MIERCOLES).resumirSemanaActual(estudiante)).isEqualTo(new ResumenPlan(1, 1));
    }

    private PlanSemanal planConUnaSesion() {
        PlanSemanal plan = new GeneradorPlan().generar(new ContextoPlan(estudiante, MIERCOLES, Instant.now(), 25, null),
                List.of(new TemaPlanificable(materia, tema, "ALTA", false, null)), List.of()).orElseThrow();
        when(planes.buscarPorSemana(estudiante, LUNES)).thenReturn(Optional.of(plan));
        return plan;
    }

    private ServicioPlanSemanal servicio(LocalDate hoy) {
        Clock reloj = Clock.fixed(hoy.atTime(9, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        return new ServicioPlanSemanal(planes, repasos, catalogo, habitos, new GeneradorPlan(), reloj);
    }
}
