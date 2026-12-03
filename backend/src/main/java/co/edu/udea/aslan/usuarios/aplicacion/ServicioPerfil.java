package co.edu.udea.aslan.usuarios.aplicacion;

import co.edu.udea.aslan.shared.dominio.IRepositorio;
import co.edu.udea.aslan.shared.dominio.NoAutenticadoException;
import co.edu.udea.aslan.usuarios.dominio.ContrasenaActualIncorrectaException;
import co.edu.udea.aslan.usuarios.dominio.ContrasenaInseguraException;
import co.edu.udea.aslan.usuarios.dominio.CorreoNoDisponibleException;
import co.edu.udea.aslan.usuarios.dominio.Cuenta;
import co.edu.udea.aslan.usuarios.dominio.Estudiante;
import co.edu.udea.aslan.usuarios.dominio.ICuentaRepositorio;
import co.edu.udea.aslan.usuarios.dominio.IPoliticaContrasena;
import co.edu.udea.aslan.usuarios.dominio.IServicioHash;
import co.edu.udea.aslan.usuarios.dominio.ResultadoValidacion;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ServicioPerfil {

    private final ICuentaRepositorio cuentas;
    private final IRepositorio<Estudiante> estudiantes;
    private final IServicioHash hasher;
    private final IPoliticaContrasena politica;

    public ServicioPerfil(ICuentaRepositorio cuentas, IRepositorio<Estudiante> estudiantes, IServicioHash hasher,
                          IPoliticaContrasena politica) {
        this.cuentas = cuentas;
        this.estudiantes = estudiantes;
        this.hasher = hasher;
        this.politica = politica;
    }

    @Transactional(readOnly = true)
    public Perfil consultar(UUID estudianteId) {
        return perfilDe(buscarEstudiante(estudianteId), buscarCuenta(estudianteId));
    }

    @Transactional
    public Perfil actualizar(UUID estudianteId, CambiosPerfil cambios) {
        Estudiante estudiante = buscarEstudiante(estudianteId);
        Cuenta cuenta = buscarCuenta(estudianteId);
        String correoNuevo = Cuenta.normalizarCorreo(cambios.correo());
        boolean cambiaCorreo = !correoNuevo.equals(cuenta.getCorreo());

        if ((cambiaCorreo || cambios.cambiaContrasena()) && !contrasenaActualValida(cuenta, cambios)) {
            throw new ContrasenaActualIncorrectaException();
        }
        if (cambiaCorreo && cuentas.existeCorreo(correoNuevo)) {
            throw new CorreoNoDisponibleException();
        }
        if (cambios.cambiaContrasena()) {
            cuenta.cambiarContrasena(hasher.generarHash(validarContrasenaNueva(cambios.contrasenaNueva())));
        }
        cuenta.cambiarCorreo(correoNuevo);
        estudiante.cambiarNombre(cambios.nombre());
        estudiantes.guardar(estudiante);
        cuentas.guardar(cuenta);
        return perfilDe(estudiante, cuenta);
    }

    private boolean contrasenaActualValida(Cuenta cuenta, CambiosPerfil cambios) {
        return cambios.contrasenaActual() != null && cuenta.verificar(cambios.contrasenaActual(), hasher);
    }

    private String validarContrasenaNueva(String contrasena) {
        ResultadoValidacion resultado = politica.validar(contrasena);
        if (!resultado.esValido()) {
            throw new ContrasenaInseguraException(politica.describirRequisitos(), resultado.errores());
        }
        return contrasena;
    }

    private Estudiante buscarEstudiante(UUID estudianteId) {
        return estudiantes.buscarPorId(estudianteId).orElseThrow(NoAutenticadoException::new);
    }

    private Cuenta buscarCuenta(UUID estudianteId) {
        return cuentas.buscarPorId(estudianteId).orElseThrow(NoAutenticadoException::new);
    }

    private static Perfil perfilDe(Estudiante estudiante, Cuenta cuenta) {
        return new Perfil(estudiante.getId(), estudiante.getNombre(), cuenta.getCorreo());
    }
}
