package co.edu.udea.aslan.planificador.aplicacion;

import co.edu.udea.aslan.planificador.dominio.ContextoPlan;
import co.edu.udea.aslan.planificador.dominio.GeneradorPlan;
import co.edu.udea.aslan.planificador.dominio.IPlanRepositorio;
import co.edu.udea.aslan.planificador.dominio.PlanSemanal;
import co.edu.udea.aslan.planificador.dominio.TemaPlanificable;
import co.edu.udea.aslan.shared.dominio.EventoTemaEliminado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SincronizadorPlanTest {

    private static final LocalDate LUNES = LocalDate.of(2026, 11, 30);

    private final UUID estudiante = UUID.randomUUID();
    private final UUID materia = UUID.randomUUID();
    private final UUID tema = UUID.randomUUID();

    @Mock
    private IPlanRepositorio planes;

    private SincronizadorPlan sincronizador;
    private PlanSemanal plan;

    @BeforeEach
    void preparar() {
        sincronizador = new SincronizadorPlan(planes);
        plan = new GeneradorPlan().generar(new ContextoPlan(estudiante, LUNES, Instant.now(), 25, null),
                List.of(new TemaPlanificable(materia, tema, "ALTA", false, null)), List.of()).orElseThrow();
    }

    @Test
    void alEliminarUnTemaQuitaSusSesionesDelPlan() {
        when(planes.listarPorEstudiante(estudiante)).thenReturn(List.of(plan));

        sincronizador.alEliminarTema(new EventoTemaEliminado(estudiante, tema));

        assertThat(plan.estaVacio()).isTrue();
        verify(planes).guardar(plan);
    }
}
