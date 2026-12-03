package co.edu.udea.aslan.usuarios.aplicacion;

public record CambiosPerfil(String nombre, String correo, String contrasenaActual, String contrasenaNueva) {

    boolean cambiaContrasena() {
        return contrasenaNueva != null && !contrasenaNueva.isEmpty();
    }
}
