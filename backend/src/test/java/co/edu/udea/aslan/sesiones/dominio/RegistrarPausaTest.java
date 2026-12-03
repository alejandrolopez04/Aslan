package co.edu.udea.aslan.sesiones.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegistrarPausaTest {

    private static final Instant AHORA = Instant.parse("2026-11-05T15:00:00Z");

    private final ConfiguracionPomodoro cfg = ConfiguracionPomodoro.estandar(UUID.randomUUID());
    private SesionEstudio sesion;

    @BeforeEach
    void iniciarPomodoro() {
        sesion = SesionEstudio.iniciar(cfg.getEstudianteId(), UUID.randomUUID(), UUID.randomUUID(), null, null,
                cfg, AHORA);
        sesion.iniciarCiclo();
    }

    @Test
    void pausaConMotivoPredefinidoQuedaAsociadaALaSesion() {
        Pausa pausa = sesion.registrarPausa(MotivoPausa.NOTIFICACION, "ignorado", AHORA);

        assertThat(pausa.motivo()).isEqualTo(MotivoPausa.NOTIFICACION);
        assertThat(pausa.descripcion()).isEqualTo("Notificación");
        assertThat(sesion.getPausas()).containsExactly(pausa);
    }

    @Test
    void pausaConMotivoPersonalizadoGuardaElTextoIngresado() {
        Pausa pausa = sesion.registrarPausa(MotivoPausa.PERSONALIZADO, "  Llegó un paquete  ", AHORA);

        assertThat(pausa.motivo()).isEqualTo(MotivoPausa.PERSONALIZADO);
        assertThat(pausa.descripcion()).isEqualTo("Llegó un paquete");
    }

    @Test
    void textoLibreSinMotivoSeGuardaComoPersonalizado() {
        Pausa pausa = sesion.registrarPausa(null, "Me llamó mi mamá", AHORA);

        assertThat(pausa.motivo()).isEqualTo(MotivoPausa.PERSONALIZADO);
    }

    @Test
    void pausaSinMotivoSeGuardaComoSinMotivoEspecificado() {
        Pausa pausa = sesion.registrarPausa(null, "   ", AHORA);

        assertThat(pausa.motivo()).isEqualTo(MotivoPausa.SIN_MOTIVO);
        assertThat(pausa.descripcion()).isEqualTo("Sin motivo especificado");
        assertThat(sesion.getPausas()).hasSize(1);
    }

    @Test
    void sinPomodoroActivoNoSePuedeRegistrarPausa() {
        sesion.finalizar(false, 60, AHORA);

        assertThatThrownBy(() -> sesion.registrarPausa(MotivoPausa.RUIDO_EXTERNO, null, AHORA))
                .isInstanceOf(PomodoroInactivoException.class);
    }

    @Test
    void lasPausasBajanElIndiceDeConcentracionDelRegistro() {
        sesion.registrarPausa(MotivoPausa.RUIDO_EXTERNO, null, AHORA);
        sesion.registrarPausa(null, null, AHORA);

        RegistroSesion registro = sesion.finalizar(true, 600, AHORA).orElseThrow();

        assertThat(registro.pausas()).isEqualTo(2);
        assertThat(registro.indiceConcentracion()).isEqualTo(100 - 2 * 15 - 10);
    }

    @Test
    void elIndiceDeConcentracionNoBajaDeCero() {
        RegistroSesion registro = new RegistroSesion(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), null, AHORA, 25, 1, true, 9);

        assertThat(registro.indiceConcentracion()).isZero();
    }
}
