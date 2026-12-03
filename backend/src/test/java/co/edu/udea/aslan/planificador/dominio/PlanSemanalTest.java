package co.edu.udea.aslan.planificador.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlanSemanalTest {

    private static final LocalDate LUNES = LocalDate.of(2026, 11, 30);

    private final UUID temaA = UUID.randomUUID();
    private final UUID temaB = UUID.randomUUID();
    private SesionPlanificada sesionA;
    private SesionPlanificada sesionB;
    private PlanSemanal plan;

    @BeforeEach
    void preparar() {
        sesionA = SesionPlanificada.proponer(UUID.randomUUID(), temaA, LUNES, LocalTime.of(18, 0), 25,
                TipoSesionPlan.ESTUDIO);
        sesionB = SesionPlanificada.proponer(UUID.randomUUID(), temaB, LUNES.plusDays(1), LocalTime.of(19, 0), 25,
                TipoSesionPlan.ESTUDIO);
        plan = new PlanSemanal(UUID.randomUUID(), UUID.randomUUID(), LUNES, Instant.parse("2026-11-30T08:00:00Z"),
                List.of(sesionA, sesionB));
    }

    @Test
    void laSemanaEmpiezaElLunesYSoloElLunesSeGeneraAutomaticamente() {
        assertThat(PlanSemanal.inicioDeSemana(LocalDate.of(2026, 12, 2))).isEqualTo(LUNES);
        assertThat(PlanSemanal.esDiaDeGeneracionAutomatica(LUNES)).isTrue();
        assertThat(PlanSemanal.esDiaDeGeneracionAutomatica(LUNES.plusDays(2))).isFalse();
        assertThat(plan.finDeSemana()).isEqualTo(LocalDate.of(2026, 12, 6));
    }

    @Test
    void confirmarSesionPropuestaLaMarcaComoProgramada() {
        assertThat(sesionA.getEstado()).isEqualTo(EstadoSesionPlan.PROPUESTA);

        plan.cambiarEstadoSesion(sesionA.getId(), EstadoSesionPlan.PROGRAMADA);

        assertThat(sesionA.getEstado()).isEqualTo(EstadoSesionPlan.PROGRAMADA);
    }

    @Test
    void unaSesionNoPuedeVolverAPropuesta() {
        assertThatThrownBy(() -> plan.cambiarEstadoSesion(sesionA.getId(), EstadoSesionPlan.PROPUESTA))
                .isInstanceOf(EstadoSesionNoPermitidoException.class);
    }

    @Test
    void reprogramarActualizaElHorario() {
        plan.reprogramarSesion(sesionA.getId(), LUNES.plusDays(3), LocalTime.of(9, 30));

        assertThat(sesionA.getFecha()).isEqualTo(LUNES.plusDays(3));
        assertThat(sesionA.getHora()).isEqualTo(LocalTime.of(9, 30));
    }

    @Test
    void reprogramarSobreOtraSesionAdvierteDelConflictoSinCambiarNada() {
        assertThatThrownBy(() -> plan.reprogramarSesion(sesionA.getId(), LUNES.plusDays(1), LocalTime.of(19, 15)))
                .isInstanceOf(ConflictoHorarioException.class)
                .hasMessageContaining("se cruza con otra sesión")
                .satisfies(error -> assertThat(((ConflictoHorarioException) error).getDetalles())
                        .containsEntry("sesionId", sesionB.getId().toString()));
        assertThat(sesionA.getFecha()).isEqualTo(LUNES);
        assertThat(sesionA.getHora()).isEqualTo(LocalTime.of(18, 0));
    }

    @Test
    void reprogramarJustoAlTerminarOtraSesionNoEsConflicto() {
        plan.reprogramarSesion(sesionA.getId(), LUNES.plusDays(1), LocalTime.of(19, 25));

        assertThat(sesionA.getHora()).isEqualTo(LocalTime.of(19, 25));
    }

    @Test
    void reprogramarFueraDeLaSemanaSeRechaza() {
        assertThatThrownBy(() -> plan.reprogramarSesion(sesionA.getId(), LUNES.plusDays(7), LocalTime.NOON))
                .isInstanceOf(FechaFueraDeSemanaException.class);
    }

    @Test
    void eliminarUnaSesionNoAfectaLasDemas() {
        plan.eliminarSesion(sesionA.getId());

        assertThat(plan.getSesiones()).containsExactly(sesionB);
        assertThat(sesionB.getHora()).isEqualTo(LocalTime.of(19, 0));
    }

    @Test
    void eliminarUnaSesionInexistenteFalla() {
        assertThatThrownBy(() -> plan.eliminarSesion(UUID.randomUUID()))
                .isInstanceOf(SesionPlanNoEncontradaException.class);
    }

    @Test
    void vaciarBorraTodasLasSesionesDeLaSemana() {
        plan.vaciar();

        assertThat(plan.estaVacio()).isTrue();
    }

    @Test
    void alEstudiarElTemaElDiaPlanificadoLaSesionQuedaRealizada() {
        assertThat(plan.registrarEstudioRealizado(temaA, LUNES.plusDays(1))).isFalse();
        assertThat(plan.registrarEstudioRealizado(temaA, LUNES)).isTrue();

        assertThat(sesionA.estaRealizada()).isTrue();
        assertThat(plan.contarRealizadas()).isEqualTo(1);
    }

    @Test
    void quitarLasSesionesDeUnTemaConservaLasRealizadas() {
        plan.registrarEstudioRealizado(temaA, LUNES);

        assertThat(plan.quitarSesionesDelTema(temaA)).isFalse();
        assertThat(plan.quitarSesionesDelTema(temaB)).isTrue();
        assertThat(plan.getSesiones()).containsExactly(sesionA);
    }

    @Test
    void reemplazarConservaElIdDelPlanAnterior() {
        PlanSemanal nuevo = new PlanSemanal(UUID.randomUUID(), plan.getEstudianteId(), LUNES, Instant.now(), List.of());

        assertThat(nuevo.reemplazando(plan).getId()).isEqualTo(plan.getId());
    }
}
