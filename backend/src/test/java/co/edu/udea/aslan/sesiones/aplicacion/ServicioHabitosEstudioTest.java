package co.edu.udea.aslan.sesiones.aplicacion;

import co.edu.udea.aslan.sesiones.dominio.IRegistroSesionRepositorio;
import co.edu.udea.aslan.sesiones.dominio.RachaEstudio;
import co.edu.udea.aslan.sesiones.dominio.RegistroSesion;
import co.edu.udea.aslan.shared.dominio.IRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServicioHabitosEstudioTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 2);

    private final UUID estudiante = UUID.randomUUID();

    @Mock
    private IRegistroSesionRepositorio registros;

    @Mock
    private IRepositorio<RachaEstudio> rachas;

    @Mock
    private ServicioConfiguracionPomodoro configuraciones;

    private ServicioHabitosEstudio servicio;

    @BeforeEach
    void preparar() {
        servicio = new ServicioHabitosEstudio(registros, rachas, configuraciones,
                Clock.fixed(Instant.parse("2026-12-02T15:00:00Z"), ZoneOffset.UTC));
    }

    @Test
    void laHoraProductivaEsLaHoraDeInicioMasFrecuenteDeLasSesionesCompletadas() {
        when(registros.listarPorEstudiante(estudiante)).thenReturn(List.of(
                registro("2026-11-30T19:25:00Z", true, 0),
                registro("2026-12-01T19:30:00Z", true, 1),
                registro("2026-12-01T09:25:00Z", true, 0),
                registro("2026-12-01T09:25:00Z", false, 0)));

        assertThat(servicio.horaProductiva(estudiante)).contains(LocalTime.of(19, 0));
    }

    @Test
    void conPocasSesionesNoHayHoraProductiva() {
        when(registros.listarPorEstudiante(estudiante)).thenReturn(List.of(registro("2026-12-01T19:25:00Z", true, 0)));

        assertThat(servicio.horaProductiva(estudiante)).isEmpty();
    }

    @Test
    void laActividadIncluyeElIndiceDeConcentracion() {
        when(registros.listarPorEstudiante(estudiante)).thenReturn(List.of(registro("2026-12-01T19:25:00Z", true, 2)));

        assertThat(servicio.listarActividad(estudiante))
                .containsExactly(new ActividadSesion(LocalDate.of(2026, 12, 1), 25, 2, 70, true));
    }

    @Test
    void laRachaConsultadaUsaLaRachaVigente() {
        RachaEstudio racha = new RachaEstudio(estudiante, 3, 5, HOY.minusDays(3));
        when(rachas.buscarPorId(estudiante)).thenReturn(Optional.of(racha));

        assertThat(servicio.consultarRacha(estudiante, HOY)).isEqualTo(new RachaConsultada(0, 5));
    }

    @Test
    void sinRachaDevuelveCeros() {
        when(rachas.buscarPorId(estudiante)).thenReturn(Optional.empty());

        assertThat(servicio.consultarRacha(estudiante, HOY)).isEqualTo(new RachaConsultada(0, 0));
    }

    private RegistroSesion registro(String fin, boolean completada, int pausas) {
        return new RegistroSesion(UUID.randomUUID(), estudiante, UUID.randomUUID(), UUID.randomUUID(), null,
                Instant.parse(fin), 25, 1, completada, pausas);
    }
}
