package co.edu.udea.aslan.usuarios.aplicacion;

import co.edu.udea.aslan.shared.dominio.IRepositorio;
import co.edu.udea.aslan.usuarios.dominio.ContrasenaActualIncorrectaException;
import co.edu.udea.aslan.usuarios.dominio.ContrasenaInseguraException;
import co.edu.udea.aslan.usuarios.dominio.CorreoNoDisponibleException;
import co.edu.udea.aslan.usuarios.dominio.Cuenta;
import co.edu.udea.aslan.usuarios.dominio.Estudiante;
import co.edu.udea.aslan.usuarios.dominio.ICuentaRepositorio;
import co.edu.udea.aslan.usuarios.dominio.IServicioHash;
import co.edu.udea.aslan.usuarios.dominio.PoliticaContrasenaSegura;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ServicioPerfilTest {

    @Mock
    private ICuentaRepositorio cuentas;

    @Mock
    private IRepositorio<Estudiante> estudiantes;

    @Mock
    private IServicioHash hasher;

    private ServicioPerfil servicio;
    private Estudiante estudiante;
    private Cuenta cuenta;

    @BeforeEach
    void preparar() {
        servicio = new ServicioPerfil(cuentas, estudiantes, hasher, new PoliticaContrasenaSegura());
        estudiante = Estudiante.registrar("Lina", Instant.parse("2026-11-01T10:00:00Z"));
        cuenta = Cuenta.abrir(estudiante.getId(), "lina@aslan.app", "hash-actual");
        when(estudiantes.buscarPorId(estudiante.getId())).thenReturn(Optional.of(estudiante));
        when(cuentas.buscarPorId(estudiante.getId())).thenReturn(Optional.of(cuenta));
        when(hasher.coincide("segura123", "hash-actual")).thenReturn(true);
        when(hasher.generarHash(any())).thenAnswer(invocacion -> "hash-" + invocacion.getArgument(0));
    }

    @Test
    void consultaElPerfil() {
        assertThat(servicio.consultar(estudiante.getId()))
                .isEqualTo(new Perfil(estudiante.getId(), "Lina", "lina@aslan.app"));
    }

    @Test
    void actualizacionExitosaDelNombreSinPedirContrasena() {
        Perfil perfil = servicio.actualizar(estudiante.getId(),
                new CambiosPerfil(" Lina María ", "lina@aslan.app", null, null));

        assertThat(perfil.nombre()).isEqualTo("Lina María");
        verify(estudiantes).guardar(estudiante);
        verify(cuentas).guardar(cuenta);
    }

    @Test
    void cambiarCorreoConContrasenaCorrecta() {
        Perfil perfil = servicio.actualizar(estudiante.getId(),
                new CambiosPerfil("Lina", " Nueva@Aslan.app ", "segura123", null));

        assertThat(perfil.correo()).isEqualTo("nueva@aslan.app");
        assertThat(cuenta.getCorreo()).isEqualTo("nueva@aslan.app");
    }

    @Test
    void cambiarContrasenaAplicaLaPoliticaYGuardaElHash() {
        servicio.actualizar(estudiante.getId(), new CambiosPerfil("Lina", "lina@aslan.app", "segura123", "nueva456"));

        assertThat(cuenta.getContrasenaHash()).isEqualTo("hash-nueva456");
    }

    @Test
    void contrasenaActualIncorrectaRechazaElCambioDeCorreo() {
        assertThatThrownBy(() -> servicio.actualizar(estudiante.getId(),
                new CambiosPerfil("Lina", "otra@aslan.app", "equivocada1", null)))
                .isInstanceOf(ContrasenaActualIncorrectaException.class)
                .hasMessage("La contraseña actual es incorrecta. No se guardaron los cambios.");
        verify(cuentas, never()).guardar(any());
        assertThat(cuenta.getCorreo()).isEqualTo("lina@aslan.app");
    }

    @Test
    void contrasenaActualIncorrectaRechazaElCambioDeContrasena() {
        assertThatThrownBy(() -> servicio.actualizar(estudiante.getId(),
                new CambiosPerfil("Lina", "lina@aslan.app", null, "nueva456")))
                .isInstanceOf(ContrasenaActualIncorrectaException.class);
        assertThat(cuenta.getContrasenaHash()).isEqualTo("hash-actual");
    }

    @Test
    void correoNuevoYaRegistradoNoEstaDisponible() {
        when(cuentas.existeCorreo("ocupado@aslan.app")).thenReturn(true);

        assertThatThrownBy(() -> servicio.actualizar(estudiante.getId(),
                new CambiosPerfil("Lina", "ocupado@aslan.app", "segura123", null)))
                .isInstanceOf(CorreoNoDisponibleException.class)
                .hasMessageContaining("no está disponible");
        verify(cuentas, never()).guardar(any());
    }

    @Test
    void contrasenaNuevaInseguraSeRechaza() {
        assertThatThrownBy(() -> servicio.actualizar(estudiante.getId(),
                new CambiosPerfil("Lina", "lina@aslan.app", "segura123", "corta")))
                .isInstanceOf(ContrasenaInseguraException.class);
        verify(cuentas, never()).guardar(any());
    }
}
