package co.edu.udea.aslan.materias.api;

import co.edu.udea.aslan.materias.aplicacion.ServicioTemas;
import co.edu.udea.aslan.materias.dominio.EstadoTema;
import co.edu.udea.aslan.materias.dominio.Prioridad;
import co.edu.udea.aslan.materias.dominio.Tema;
import co.edu.udea.aslan.materias.dominio.TemaNoEncontradoException;
import co.edu.udea.aslan.shared.aplicacion.IValidadorAcceso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TemasController.class)
@Import(TemasControllerTest.RelojFijo.class)
class TemasControllerTest {

    static class RelojFijo {
        @Bean
        Clock reloj() {
            return Clock.fixed(Instant.parse("2026-11-05T15:00:00Z"), ZoneOffset.UTC);
        }
    }

    private static final String TOKEN = "Bearer token-valido";
    private final UUID estudiante = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ServicioTemas servicio;

    @MockitoBean
    private IValidadorAcceso validador;

    @BeforeEach
    void autenticar() {
        when(validador.validarAcceso("token-valido")).thenReturn(Optional.of(estudiante));
    }

    @Test
    void crearTemaSinFechaLoMarcaSinVencimiento() throws Exception {
        UUID materiaId = UUID.randomUUID();
        Tema tema = Tema.nuevo("Óptica", EstadoTema.PENDIENTE, Prioridad.ALTA, null, "");
        when(servicio.crearTema(eq(estudiante), eq(materiaId), any())).thenReturn(tema);

        mockMvc.perform(post("/api/materias/{id}/temas", materiaId).header("Authorization", TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Óptica\",\"estado\":\"PENDIENTE\",\"prioridad\":\"ALTA\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sinVencimiento").value(true))
                .andExpect(jsonPath("$.fechaLimite").doesNotExist())
                .andExpect(jsonPath("$.vencido").value(false));
    }

    @Test
    void hu17EditarTemaDevuelveSusNotasYMarcaVencido() throws Exception {
        Tema tema = Tema.nuevo("Óptica", EstadoTema.EN_PROGRESO, Prioridad.ALTA, LocalDate.of(2026, 11, 1),
                "Repasar lentes");
        when(servicio.editarTema(eq(estudiante), eq(tema.getId()), any())).thenReturn(tema);

        mockMvc.perform(put("/api/temas/{id}", tema.getId()).header("Authorization", TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Óptica\",\"estado\":\"EN_PROGRESO\",\"prioridad\":\"ALTA\","
                                + "\"fechaLimite\":\"2026-11-01\",\"notas\":\"Repasar lentes\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notas").value("Repasar lentes"))
                .andExpect(jsonPath("$.vencido").value(true));
    }

    @Test
    void hu17CambiarEstadoDelTema() throws Exception {
        Tema tema = Tema.nuevo("Óptica", EstadoTema.COMPLETADO, Prioridad.ALTA, null, "");
        when(servicio.cambiarEstadoTema(estudiante, tema.getId(), EstadoTema.COMPLETADO)).thenReturn(tema);

        mockMvc.perform(patch("/api/temas/{id}/estado", tema.getId()).header("Authorization", TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"COMPLETADO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("COMPLETADO"));
    }

    @Test
    void hu17EstadoObligatorio() throws Exception {
        mockMvc.perform(patch("/api/temas/{id}/estado", UUID.randomUUID()).header("Authorization", TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("DATOS_INVALIDOS"));
        verifyNoInteractions(servicio);
    }

    @Test
    void hu18EliminarTemaDevuelve204() throws Exception {
        UUID temaId = UUID.randomUUID();

        mockMvc.perform(delete("/api/temas/{id}", temaId).header("Authorization", TOKEN))
                .andExpect(status().isNoContent());
        verify(servicio).eliminarTema(estudiante, temaId);
    }

    @Test
    void temaInexistenteDevuelve404() throws Exception {
        UUID temaId = UUID.randomUUID();
        doThrow(new TemaNoEncontradoException()).when(servicio).eliminarTema(estudiante, temaId);

        mockMvc.perform(delete("/api/temas/{id}", temaId).header("Authorization", TOKEN))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("TEMA_NO_ENCONTRADO"));
    }
}
