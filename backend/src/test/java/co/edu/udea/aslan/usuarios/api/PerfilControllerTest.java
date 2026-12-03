package co.edu.udea.aslan.usuarios.api;

import co.edu.udea.aslan.shared.aplicacion.IValidadorAcceso;
import co.edu.udea.aslan.usuarios.aplicacion.CambiosPerfil;
import co.edu.udea.aslan.usuarios.aplicacion.Perfil;
import co.edu.udea.aslan.usuarios.aplicacion.ServicioPerfil;
import co.edu.udea.aslan.usuarios.dominio.ContrasenaActualIncorrectaException;
import co.edu.udea.aslan.usuarios.dominio.CorreoNoDisponibleException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PerfilController.class)
class PerfilControllerTest {

    private static final String TOKEN = "Bearer token-valido";
    private final UUID estudiante = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ServicioPerfil servicio;

    @MockitoBean
    private IValidadorAcceso validador;

    @BeforeEach
    void autenticar() {
        when(validador.validarAcceso("token-valido")).thenReturn(Optional.of(estudiante));
    }

    @Test
    void consultarPerfil() throws Exception {
        when(servicio.consultar(estudiante)).thenReturn(new Perfil(estudiante, "Lina", "lina@aslan.app"));

        mockMvc.perform(get("/api/perfil").header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Lina"))
                .andExpect(jsonPath("$.correo").value("lina@aslan.app"));
    }

    @Test
    void actualizacionExitosaDelNombre() throws Exception {
        when(servicio.actualizar(estudiante, new CambiosPerfil("Lina María", "lina@aslan.app", null, null)))
                .thenReturn(new Perfil(estudiante, "Lina María", "lina@aslan.app"));

        mockMvc.perform(put("/api/perfil").header("Authorization", TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Lina María\",\"correo\":\"lina@aslan.app\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Lina María"));
    }

    @Test
    void contrasenaActualIncorrectaDevuelve400() throws Exception {
        when(servicio.actualizar(eq(estudiante), any())).thenThrow(new ContrasenaActualIncorrectaException());

        mockMvc.perform(put("/api/perfil").header("Authorization", TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Lina\",\"correo\":\"otra@aslan.app\",\"contrasenaActual\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("CONTRASENA_ACTUAL_INCORRECTA"))
                .andExpect(jsonPath("$.mensaje").value("La contraseña actual es incorrecta. No se guardaron los cambios."));
    }

    @Test
    void correoYaRegistradoDevuelve409() throws Exception {
        when(servicio.actualizar(eq(estudiante), any())).thenThrow(new CorreoNoDisponibleException());

        mockMvc.perform(put("/api/perfil").header("Authorization", TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Lina\",\"correo\":\"ocupado@aslan.app\",\"contrasenaActual\":\"x\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("CORREO_NO_DISPONIBLE"));
    }

    @Test
    void nombreVacioOCorreoInvalidoDevuelve400() throws Exception {
        mockMvc.perform(put("/api/perfil").header("Authorization", TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\" \",\"correo\":\"lina@aslan.app\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Ingresa tu nombre."));
        mockMvc.perform(put("/api/perfil").header("Authorization", TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Lina\",\"correo\":\"no-es-correo\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Ingresa un correo electrónico válido."));
        verifyNoInteractions(servicio);
    }
}
