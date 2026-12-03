package co.edu.udea.aslan.planificador.api;

import co.edu.udea.aslan.planificador.aplicacion.CambioSesionPlan;
import co.edu.udea.aslan.planificador.aplicacion.NombresCatalogo;
import co.edu.udea.aslan.planificador.aplicacion.PlanConsultado;
import co.edu.udea.aslan.planificador.aplicacion.RepasoConsultado;
import co.edu.udea.aslan.planificador.aplicacion.ResultadoCalificacion;
import co.edu.udea.aslan.planificador.aplicacion.ServicioPlanSemanal;
import co.edu.udea.aslan.planificador.aplicacion.ServicioRepasos;
import co.edu.udea.aslan.planificador.dominio.AlgoritmoSM2;
import co.edu.udea.aslan.planificador.dominio.CalificacionInvalidaException;
import co.edu.udea.aslan.planificador.dominio.ConflictoHorarioException;
import co.edu.udea.aslan.planificador.dominio.ContextoPlan;
import co.edu.udea.aslan.planificador.dominio.EstadoSesionPlan;
import co.edu.udea.aslan.planificador.dominio.GeneradorPlan;
import co.edu.udea.aslan.planificador.dominio.PlanSemanal;
import co.edu.udea.aslan.planificador.dominio.Repaso;
import co.edu.udea.aslan.planificador.dominio.SinTemasParaPlanificarException;
import co.edu.udea.aslan.planificador.dominio.TemaPlanificable;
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

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({PlanesController.class, RepasosController.class})
class PlanificadorControllerTest {

    private static final LocalDate MIERCOLES = LocalDate.of(2026, 12, 2);
    private static final String TOKEN = "Bearer token";

    private final UUID estudiante = UUID.randomUUID();
    private final UUID materia = UUID.randomUUID();
    private final UUID tema = UUID.randomUUID();
    private final NombresCatalogo nombres = mock(NombresCatalogo.class);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ServicioPlanSemanal planes;

    @MockitoBean
    private ServicioRepasos repasos;

    @MockitoBean
    private IValidadorAcceso validador;

    @BeforeEach
    void autenticar() {
        when(validador.validarAcceso("token")).thenReturn(Optional.of(estudiante));
        when(nombres.materia(materia)).thenReturn("Física");
        when(nombres.tema(tema)).thenReturn("Óptica");
    }

    @Test
    void generarDevuelveElPlanConNombres() throws Exception {
        when(planes.generarSemanaActual(estudiante)).thenReturn(new PlanConsultado(plan(), nombres));

        enviar(post("/api/planes/semana-actual"), "")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inicioSemana").value("2026-11-30"))
                .andExpect(jsonPath("$.sesiones[0].materia").value("Física"))
                .andExpect(jsonPath("$.sesiones[0].tema").value("Óptica"))
                .andExpect(jsonPath("$.sesiones[0].hora").value("18:00"))
                .andExpect(jsonPath("$.sesiones[0].estado").value("PROPUESTA"))
                .andExpect(jsonPath("$.sesiones[0].tipo").value("ESTUDIO"));
    }

    @Test
    void sinMateriasNiTemasDevuelve409ConElMensaje() throws Exception {
        when(planes.generarSemanaActual(estudiante)).thenThrow(new SinTemasParaPlanificarException());

        enviar(post("/api/planes/semana-actual"), "")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("SIN_TEMAS_PARA_PLANIFICAR"));
    }

    @Test
    void sinPlanDevuelve204() throws Exception {
        when(planes.consultarSemanaActual(estudiante)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/planes/semana-actual").header("Authorization", TOKEN))
                .andExpect(status().isNoContent());
    }

    @Test
    void confirmarSesionLaDevuelveProgramada() throws Exception {
        PlanSemanal plan = plan();
        UUID sesionId = plan.getSesiones().get(0).getId();
        when(planes.actualizarSesion(estudiante, sesionId,
                new CambioSesionPlan(EstadoSesionPlan.PROGRAMADA, null, null))).thenAnswer(invocacion -> {
                    plan.cambiarEstadoSesion(sesionId, EstadoSesionPlan.PROGRAMADA);
                    return new PlanConsultado(plan, nombres);
                });

        enviar(patch("/api/planes/semana-actual/sesiones/{id}", sesionId), "{\"estado\":\"PROGRAMADA\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sesiones[0].estado").value("PROGRAMADA"));
    }

    @Test
    void reprogramarConConflictoDevuelve409ConLaOtraSesion() throws Exception {
        PlanSemanal plan = plan();
        UUID sesionId = UUID.randomUUID();
        when(planes.actualizarSesion(estudiante, sesionId, new CambioSesionPlan(null, MIERCOLES,
                LocalTime.of(18, 10)))).thenThrow(new ConflictoHorarioException(plan.getSesiones().get(0)));

        enviar(patch("/api/planes/semana-actual/sesiones/{id}", sesionId),
                "{\"fecha\":\"2026-12-02\",\"hora\":\"18:10\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("CONFLICTO_HORARIO"))
                .andExpect(jsonPath("$.detalles.hora").value("18:00"));
    }

    @Test
    void eliminarSesionYPlanCompleto() throws Exception {
        UUID sesionId = UUID.randomUUID();
        when(planes.eliminarSesion(estudiante, sesionId)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/planes/semana-actual/sesiones/{id}", sesionId).header("Authorization", TOKEN))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/planes/semana-actual").header("Authorization", TOKEN))
                .andExpect(status().isNoContent());
        verify(planes).eliminarPlan(estudiante);
    }

    @Test
    void calificarRepasoDevuelveElSiguienteIntervalo() throws Exception {
        Repaso repaso = Repaso.programarPrimero(estudiante, materia, tema, MIERCOLES, new AlgoritmoSM2());
        Repaso siguiente = repaso.calificar(5, MIERCOLES, new AlgoritmoSM2());
        when(repasos.calificar(estudiante, repaso.getId(), 5)).thenReturn(new ResultadoCalificacion(
                new RepasoConsultado(repaso, "Física", "Óptica"), new RepasoConsultado(siguiente, "Física", "Óptica")));

        enviar(post("/api/repasos/{id}/calificacion", repaso.getId()), "{\"calificacion\":5}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completado.calificacion").value(5))
                .andExpect(jsonPath("$.completado.estado").value("COMPLETADO"))
                .andExpect(jsonPath("$.siguiente.intervaloDias").value(6))
                .andExpect(jsonPath("$.siguiente.fechaProgramada").value("2026-12-08"));
    }

    @Test
    void calificacionFueraDeRangoOVaciaDevuelve400() throws Exception {
        UUID repasoId = UUID.randomUUID();
        when(repasos.calificar(eq(estudiante), eq(repasoId), anyInt())).thenThrow(new CalificacionInvalidaException());

        enviar(post("/api/repasos/{id}/calificacion", repasoId), "{\"calificacion\":7}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Selecciona una calificación entre 1 y 5."));
        enviar(post("/api/repasos/{id}/calificacion", repasoId), "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Selecciona una calificación entre 1 y 5."));
    }

    @Test
    void repasoSinCalificarQuedaPendiente() throws Exception {
        Repaso repaso = Repaso.programarPrimero(estudiante, materia, tema, MIERCOLES, new AlgoritmoSM2());
        repaso.dejarSinCalificar();
        when(repasos.dejarSinCalificar(estudiante, repaso.getId()))
                .thenReturn(new RepasoConsultado(repaso, "Física", "Óptica"));

        enviar(patch("/api/repasos/{id}/sin-calificar", repaso.getId()), "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PENDIENTE_CALIFICAR"))
                .andExpect(jsonPath("$.intervaloDias").value(1));
    }

    @Test
    void listarRepasos() throws Exception {
        Repaso repaso = Repaso.programarPrimero(estudiante, materia, tema, MIERCOLES, new AlgoritmoSM2());
        when(repasos.listar(estudiante)).thenReturn(List.of(new RepasoConsultado(repaso, "Física", "Óptica")));

        mockMvc.perform(get("/api/repasos").header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tema").value("Óptica"))
                .andExpect(jsonPath("$[0].factorFacilidad").value(2.5));
        verifyNoInteractions(planes);
    }

    private PlanSemanal plan() {
        return new GeneradorPlan().generar(new ContextoPlan(estudiante, MIERCOLES, Instant.now(), 25,
                LocalTime.of(18, 0)), List.of(new TemaPlanificable(materia, tema, "ALTA", false, null)), List.of())
                .orElseThrow();
    }

    private ResultActions enviar(MockHttpServletRequestBuilder peticion, String json) throws Exception {
        return mockMvc.perform(peticion.header("Authorization", TOKEN)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
