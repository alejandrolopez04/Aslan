package co.edu.udea.aslan.tablero.aplicacion;

import co.edu.udea.aslan.materias.aplicacion.IConsultaProgreso;
import co.edu.udea.aslan.materias.aplicacion.ProgresoMateria;
import co.edu.udea.aslan.planificador.aplicacion.IConsultaPlan;
import co.edu.udea.aslan.planificador.aplicacion.ResumenPlan;
import co.edu.udea.aslan.sesiones.aplicacion.ActividadSesion;
import co.edu.udea.aslan.sesiones.aplicacion.IConsultaActividad;
import co.edu.udea.aslan.sesiones.aplicacion.RachaConsultada;
import co.edu.udea.aslan.tablero.dominio.PuntoTendencia;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServicioTableroTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 2);

    private final UUID estudiante = UUID.randomUUID();

    @Mock
    private IConsultaActividad actividad;

    @Mock
    private IConsultaProgreso progreso;

    @Mock
    private IConsultaPlan plan;

    @Test
    void reuneTendenciaAvanceComparacionDelPlanYRacha() {
        ProgresoMateria critica = new ProgresoMateria(UUID.randomUUID(), "Cálculo", 0.2, 5, 2, true);
        when(actividad.listarActividad(estudiante)).thenReturn(List.of(
                new ActividadSesion(HOY, 25, 1, 85, true),
                new ActividadSesion(HOY.minusDays(1), 50, 0, 100, true)));
        when(actividad.consultarRacha(estudiante, HOY)).thenReturn(new RachaConsultada(2, 4));
        when(progreso.consultarProgreso(estudiante)).thenReturn(List.of(critica));
        when(plan.resumirSemanaActual(estudiante)).thenReturn(new ResumenPlan(5, 2));
        ServicioTablero servicio = new ServicioTablero(actividad, progreso, plan,
                Clock.fixed(Instant.parse("2026-12-02T15:00:00Z"), ZoneOffset.UTC));

        Tablero tablero = servicio.consultar(estudiante);

        assertThat(tablero.hayActividad()).isTrue();
        assertThat(tablero.concentracionSemanal())
                .containsExactly(new PuntoTendencia("M", 100), new PuntoTendencia("X", 85));
        assertThat(tablero.materias()).containsExactly(critica);
        assertThat(tablero.plan()).isEqualTo(new ResumenPlan(5, 2));
        assertThat(tablero.racha()).isEqualTo(new RachaConsultada(2, 4));
        assertThat(tablero.minutosSemana()).isEqualTo(75);
        assertThat(tablero.actividad()).hasSize(ServicioTablero.DIAS_DE_ACTIVIDAD);
    }
}
