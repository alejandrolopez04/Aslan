package co.edu.udea.aslan.materias.api;

import co.edu.udea.aslan.materias.aplicacion.ServicioMaterias;
import co.edu.udea.aslan.materias.dominio.EliminacionRequiereConfirmacionException;
import co.edu.udea.aslan.materias.dominio.EstadoTema;
import co.edu.udea.aslan.materias.dominio.Materia;
import co.edu.udea.aslan.materias.dominio.MateriaDuplicadaException;
import co.edu.udea.aslan.materias.dominio.NombreObligatorioException;
import co.edu.udea.aslan.materias.dominio.Prioridad;
import co.edu.udea.aslan.materias.dominio.Tema;
import co.edu.udea.aslan.shared.aplicacion.IValidadorAcceso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MateriasController.class)
@Import(MateriasControllerTest.RelojFijo.class)
class MateriasControllerTest {

    static class RelojFijo {
        @org.springframework.context.annotation.Bean
        Clock reloj() {
            return Clock.fixed(Instant.parse("2026-11-05T15:00:00Z"), ZoneOffset.UTC);
        }
    }

    private static final String TOKEN = "Bearer token-valido";
    private final UUID estudiante = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ServicioMaterias servicio;

    @MockitoBean
    private IValidadorAcceso validador;

    @BeforeEach
    void autenticar() {
        when(validador.validarAcceso("token-valido")).thenReturn(Optional.of(estudiante));
    }

    @Test
    void crearMateriaDevuelve201() throws Exception {
        Materia materia = Materia.crear(estudiante, "Física", "blue", "science");
        when(servicio.crearMateria(estudiante, "Física", "blue", "science", false)).thenReturn(materia);

        mockMvc.perform(post("/api/materias").header("Authorization", TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Física\",\"color\":\"blue\",\"icono\":\"science\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Física"))
                .andExpect(jsonPath("$.progreso").value(0.0))
                .andExpect(jsonPath("$.temas").isEmpty());
    }

    @Test
    void nombreVacioDevuelve400() throws Exception {
        when(servicio.crearMateria(any(), any(), anyString(), anyString(), anyBoolean()))
                .thenThrow(new NombreObligatorioException("Ingresa un nombre para la materia."));

        mockMvc.perform(post("/api/materias").header("Authorization", TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\",\"color\":\"blue\",\"icono\":\"science\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("NOMBRE_OBLIGATORIO"))
                .andExpect(jsonPath("$.mensaje").value("Ingresa un nombre para la materia."));
    }

    @Test
    void nombreDuplicadoDevuelve409ComoAdvertencia() throws Exception {
        when(servicio.crearMateria(any(), any(), anyString(), anyString(), eq(false)))
                .thenThrow(new MateriaDuplicadaException());

        mockMvc.perform(post("/api/materias").header("Authorization", TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Física\",\"color\":\"blue\",\"icono\":\"science\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("MATERIA_DUPLICADA"));
    }

    @Test
    void listarMuestraLasMateriasConSusTemas() throws Exception {
        Materia materia = Materia.crear(estudiante, "Física", "blue", "science");
        materia.agregarTema(Tema.nuevo("Óptica", EstadoTema.COMPLETADO, Prioridad.BAJA, null, ""));
        when(servicio.listarMaterias(estudiante)).thenReturn(List.of(materia));

        mockMvc.perform(get("/api/materias").header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Física"))
                .andExpect(jsonPath("$[0].progreso").value(1.0))
                .andExpect(jsonPath("$[0].temas[0].nombre").value("Óptica"));
    }

    @Test
    void hu19ListarIncluyeProgresoTemasVencidosYEnRiesgo() throws Exception {
        Materia materia = Materia.crear(estudiante, "Física", "blue", "science");
        materia.agregarTema(Tema.nuevo("Óptica", EstadoTema.PENDIENTE, Prioridad.ALTA,
                LocalDate.of(2026, 11, 8), ""));
        materia.agregarTema(Tema.nuevo("Ondas", EstadoTema.COMPLETADO, Prioridad.ALTA, null, ""));
        materia.agregarTema(Tema.nuevo("Calor", EstadoTema.PENDIENTE, Prioridad.ALTA,
                LocalDate.of(2026, 11, 1), ""));
        when(servicio.listarMaterias(estudiante)).thenReturn(List.of(materia));

        mockMvc.perform(get("/api/materias").header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].temasVencidos").value(1))
                .andExpect(jsonPath("$[0].temasEnRiesgo").value(1))
                .andExpect(jsonPath("$[0].temas[0].enRiesgo").value(true))
                .andExpect(jsonPath("$[0].temas[2].vencido").value(true));
    }

    @Test
    void hu14EditarMateriaDevuelveLosCambios() throws Exception {
        Materia materia = Materia.crear(estudiante, "Física II", "red", "book");
        when(servicio.editarMateria(estudiante, materia.getId(), "Física II", "red", "book")).thenReturn(materia);

        mockMvc.perform(put("/api/materias/{id}", materia.getId()).header("Authorization", TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Física II\",\"color\":\"red\",\"icono\":\"book\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Física II"))
                .andExpect(jsonPath("$.color").value("red"));
    }

    @Test
    void hu14ArchivarYReactivarMateria() throws Exception {
        Materia materia = Materia.crear(estudiante, "Física", "blue", "science");
        materia.archivar();
        when(servicio.archivarMateria(estudiante, materia.getId())).thenReturn(materia);

        mockMvc.perform(patch("/api/materias/{id}/archivar", materia.getId()).header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.archivada").value(true));

        Materia reactivada = Materia.crear(estudiante, "Física", "blue", "science");
        when(servicio.reactivarMateria(estudiante, materia.getId())).thenReturn(reactivada);
        mockMvc.perform(patch("/api/materias/{id}/reactivar", materia.getId()).header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.archivada").value(false));
    }

    @Test
    void hu15EliminarMateriaConfirmadaDevuelve204() throws Exception {
        UUID materiaId = UUID.randomUUID();

        mockMvc.perform(delete("/api/materias/{id}", materiaId).param("confirmado", "true")
                        .header("Authorization", TOKEN))
                .andExpect(status().isNoContent());
        verify(servicio).eliminarMateria(estudiante, materiaId, true);
    }

    @Test
    void hu15EliminarSinConfirmarConTemasPendientesAdvierte() throws Exception {
        UUID materiaId = UUID.randomUUID();
        doThrow(new EliminacionRequiereConfirmacionException(2))
                .when(servicio).eliminarMateria(estudiante, materiaId, false);

        mockMvc.perform(delete("/api/materias/{id}", materiaId).header("Authorization", TOKEN))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("ELIMINACION_REQUIERE_CONFIRMACION"))
                .andExpect(jsonPath("$.detalles.temasPendientes").value(2));
    }

    @Test
    void idConFormatoInvalidoDevuelve400() throws Exception {
        mockMvc.perform(patch("/api/materias/no-es-un-uuid/archivar").header("Authorization", TOKEN))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("DATOS_INVALIDOS"))
                .andExpect(jsonPath("$.mensaje").value("Los datos enviados no son válidos."));
        verifyNoInteractions(servicio);
    }

    @Test
    void sinTokenValidoDevuelve401() throws Exception {
        mockMvc.perform(get("/api/materias").header("Authorization", "Bearer cerrado"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
        mockMvc.perform(get("/api/materias"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(servicio);
    }
}
