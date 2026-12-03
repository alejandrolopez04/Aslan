package co.edu.udea.aslan.planificador.dominio;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class GeneradorPlanTest {

    private static final LocalDate LUNES = LocalDate.of(2026, 11, 30);
    private static final Instant AHORA = Instant.parse("2026-11-30T08:00:00Z");

    private final GeneradorPlan generador = new GeneradorPlan();
    private final UUID estudiante = UUID.randomUUID();
    private final UUID materia = UUID.randomUUID();

    @Test
    void elLunesDistribuyeLosTemasPorCargaEnLosHorariosPorDefecto() {
        TemaPlanificable baja = tema("BAJA", false, null);
        TemaPlanificable alta = tema("ALTA", false, null);
        TemaPlanificable urgente = tema("MEDIA", true, LUNES.plusDays(3));

        PlanSemanal plan = generador.generar(contexto(LUNES, null), List.of(baja, alta, urgente), List.of())
                .orElseThrow();

        assertThat(plan.getInicioSemana()).isEqualTo(LUNES);
        assertThat(plan.getSesiones()).extracting(SesionPlanificada::getTemaId)
                .containsExactly(urgente.temaId(), alta.temaId(), baja.temaId());
        assertThat(plan.getSesiones()).extracting(SesionPlanificada::getFecha)
                .containsExactly(LUNES, LUNES.plusDays(1), LUNES.plusDays(2));
        assertThat(plan.getSesiones()).extracting(SesionPlanificada::getHora)
                .containsExactly(LocalTime.of(18, 0), LocalTime.of(19, 0), LocalTime.of(18, 0));
        assertThat(plan.getSesiones()).allSatisfy(sesion -> {
            assertThat(sesion.getEstado()).isEqualTo(EstadoSesionPlan.PROPUESTA);
            assertThat(sesion.getDuracionMin()).isEqualTo(25);
            assertThat(sesion.getTipo()).isEqualTo(TipoSesionPlan.ESTUDIO);
        });
    }

    @Test
    void usaElHorarioProductivoDelEstudianteCuandoLoConoce() {
        PlanSemanal plan = generador.generar(contexto(LUNES, LocalTime.of(8, 0)),
                List.of(tema("ALTA", false, null), tema("MEDIA", false, null)), List.of()).orElseThrow();

        assertThat(plan.getSesiones()).extracting(SesionPlanificada::getHora).containsOnly(LocalTime.of(8, 0));
    }

    @Test
    void incluyeLosRepasosDeLaSemanaComoSesionesDeRepaso() {
        Repaso deLaSemana = repaso(LUNES.plusDays(3));
        Repaso atrasado = repaso(LUNES.minusDays(2));
        Repaso deOtraSemana = repaso(LUNES.plusDays(8));

        PlanSemanal plan = generador.generar(contexto(LUNES, null), List.of(),
                List.of(deLaSemana, atrasado, deOtraSemana)).orElseThrow();

        assertThat(plan.getSesiones()).extracting(SesionPlanificada::getTemaId)
                .containsExactly(atrasado.getTemaId(), deLaSemana.getTemaId());
        assertThat(plan.getSesiones()).extracting(SesionPlanificada::getFecha)
                .containsExactly(LUNES, LUNES.plusDays(3));
        assertThat(plan.getSesiones()).allSatisfy(sesion -> {
            assertThat(sesion.getTipo()).isEqualTo(TipoSesionPlan.REPASO);
            assertThat(sesion.getHora()).isEqualTo(LocalTime.of(19, 0));
            assertThat(sesion.getDuracionMin()).isEqualTo(20);
        });
    }

    @Test
    void sinTemasNiRepasosNoGeneraPlan() {
        assertThat(generador.generar(contexto(LUNES, null), List.of(), List.of())).isEmpty();
    }

    @Test
    void lasSesionesDelMismoDiaNoSeCruzan() {
        LocalDate domingo = LUNES.plusDays(6);
        List<TemaPlanificable> temas = List.of(tema("ALTA", false, null), tema("ALTA", false, null));

        PlanSemanal plan = generador.generar(contexto(domingo, null), temas, List.of(repaso(domingo)))
                .orElseThrow();

        assertThat(plan.getSesiones()).extracting(SesionPlanificada::getFecha).containsOnly(domingo);
        assertThat(plan.getSesiones()).extracting(SesionPlanificada::getHora)
                .containsExactly(LocalTime.of(10, 0), LocalTime.of(10, 35), LocalTime.of(19, 0));
    }

    @Test
    void limitaLaCantidadDeSesionesDeEstudio() {
        List<TemaPlanificable> temas = IntStream.range(0, 10).mapToObj(i -> tema("MEDIA", false, null)).toList();

        PlanSemanal plan = generador.generar(contexto(LUNES, null), temas, List.of()).orElseThrow();

        assertThat(plan.getSesiones()).hasSize(GeneradorPlan.MAXIMO_SESIONES_ESTUDIO);
    }

    private ContextoPlan contexto(LocalDate hoy, LocalTime horaProductiva) {
        return new ContextoPlan(estudiante, hoy, AHORA, 25, horaProductiva);
    }

    private TemaPlanificable tema(String prioridad, boolean enProgreso, LocalDate fechaLimite) {
        return new TemaPlanificable(materia, UUID.randomUUID(), prioridad, enProgreso, fechaLimite);
    }

    private Repaso repaso(LocalDate fecha) {
        return new Repaso(UUID.randomUUID(), estudiante, materia, UUID.randomUUID(), fecha,
                new IntervaloRepaso(1, 2.5, 1), EstadoRepaso.PROGRAMADO, null, null);
    }
}
