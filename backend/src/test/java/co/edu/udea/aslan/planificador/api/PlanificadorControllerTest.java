package co.edu.udea.aslan.planificador.api;

import co.edu.udea.aslan.planificador.aplicacion.RepasoConsultado;
import co.edu.udea.aslan.planificador.aplicacion.ServicioRepasos;
import co.edu.udea.aslan.planificador.dominio.AlgoritmoSM2;
import co.edu.udea.aslan.planificador.dominio.Repaso;
import co.edu.udea.aslan.shared.aplicacion.IValidadorAcceso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RepasosController.class)
class PlanificadorControllerTest {

    private static final LocalDate MIERCOLES = LocalDate.of(2026, 12, 2);
    private static final String TOKEN = "Bearer token";

    private final UUID estudiante = UUID.randomUUID();
    private final UUID materia = UUID.randomUUID();
    private final UUID tema = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ServicioRepasos repasos;

    @MockitoBean
    private IValidadorAcceso validador;

    @BeforeEach
    void autenticar() {
        when(validador.validarAcceso("token")).thenReturn(Optional.of(estudiante));
    }

    @Test
    void listarRepasos() throws Exception {
        Repaso repaso = Repaso.programarPrimero(estudiante, materia, tema, MIERCOLES, new AlgoritmoSM2());
        when(repasos.listar(estudiante)).thenReturn(List.of(new RepasoConsultado(repaso, "Física", "Óptica")));

        mockMvc.perform(get("/api/repasos").header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tema").value("Óptica"))
                .andExpect(jsonPath("$[0].factorFacilidad").value(2.5));
    }

    private ResultActions enviar(MockHttpServletRequestBuilder peticion, String json) throws Exception {
        return mockMvc.perform(peticion.header("Authorization", TOKEN)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
