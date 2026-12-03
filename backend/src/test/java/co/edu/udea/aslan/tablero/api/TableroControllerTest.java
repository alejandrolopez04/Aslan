package co.edu.udea.aslan.tablero.api;

import co.edu.udea.aslan.materias.aplicacion.ProgresoMateria;
import co.edu.udea.aslan.planificador.aplicacion.ResumenPlan;
import co.edu.udea.aslan.sesiones.aplicacion.RachaConsultada;
import co.edu.udea.aslan.shared.aplicacion.IValidadorAcceso;
import co.edu.udea.aslan.tablero.aplicacion.ServicioTablero;
import co.edu.udea.aslan.tablero.aplicacion.Tablero;
import co.edu.udea.aslan.tablero.dominio.ActividadDiaria;
import co.edu.udea.aslan.tablero.dominio.PuntoTendencia;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TableroController.class)
class TableroControllerTest {

    private final UUID estudiante = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ServicioTablero servicio;

    @MockitoBean
    private IValidadorAcceso validador;

    @Test
    void devuelveTendenciaMateriaCriticaPlanYRacha() throws Exception {
        when(validador.validarAcceso("token")).thenReturn(Optional.of(estudiante));
        when(servicio.consultar(estudiante)).thenReturn(new Tablero(true,
                List.of(new PuntoTendencia("X", 85)), List.of(new PuntoTendencia("S4", 80)),
                List.of(new ProgresoMateria(UUID.randomUUID(), "Cálculo", 0.2, 5, 2, true)), new ResumenPlan(5, 2),
                new RachaConsultada(3, 3), 75,
                List.of(new ActividadDiaria(LocalDate.of(2026, 12, 2), 50, 2, 1, 85))));

        mockMvc.perform(get("/api/tablero").header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hayActividad").value(true))
                .andExpect(jsonPath("$.concentracionSemanal[0].valor").value(85))
                .andExpect(jsonPath("$.concentracionMensual[0].etiqueta").value("S4"))
                .andExpect(jsonPath("$.materias[0].progreso").value(20))
                .andExpect(jsonPath("$.materias[0].critica").value(true))
                .andExpect(jsonPath("$.sesionesPlanificadas").value(5))
                .andExpect(jsonPath("$.sesionesRealizadas").value(2))
                .andExpect(jsonPath("$.rachaActual").value(3))
                .andExpect(jsonPath("$.rachaMaxima").value(3))
                .andExpect(jsonPath("$.actividad[0].fecha").value("2026-12-02"));
    }

    @Test
    void sinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/tablero")).andExpect(status().isUnauthorized());
    }
}
