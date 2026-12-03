package co.edu.udea.aslan.planificador.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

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
    }

    @Test
    void quitarLasSesionesDeUnTemaConservaLasRealizadas() {
        SesionPlanificada realizada = new SesionPlanificada(UUID.randomUUID(), UUID.randomUUID(), temaA, LUNES,
                LocalTime.of(18, 0), 25, TipoSesionPlan.ESTUDIO, EstadoSesionPlan.REALIZADA);
        PlanSemanal conRealizada = new PlanSemanal(UUID.randomUUID(), UUID.randomUUID(), LUNES, Instant.now(),
                List.of(realizada, sesionB));

        assertThat(conRealizada.quitarSesionesDelTema(temaA)).isFalse();
        assertThat(conRealizada.quitarSesionesDelTema(temaB)).isTrue();
        assertThat(conRealizada.getSesiones()).containsExactly(realizada);
    }

    @Test
    void reemplazarConservaElIdDelPlanAnterior() {
        PlanSemanal nuevo = new PlanSemanal(UUID.randomUUID(), plan.getEstudianteId(), LUNES, Instant.now(), List.of());

        assertThat(nuevo.reemplazando(plan).getId()).isEqualTo(plan.getId());
    }
}
