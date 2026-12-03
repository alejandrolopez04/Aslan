package co.edu.udea.aslan.usuarios.api;

import co.edu.udea.aslan.usuarios.aplicacion.CambiosPerfil;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SolicitudPerfilDto(
        @NotBlank(message = "Ingresa tu nombre.")
        @Size(max = 120, message = "El nombre no puede superar 120 caracteres.")
        String nombre,

        @NotBlank(message = "Ingresa un correo electrónico válido.")
        @Email(regexp = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$", message = "Ingresa un correo electrónico válido.")
        @Size(max = 254, message = "Ingresa un correo electrónico válido.")
        String correo,

        String contrasenaActual,
        String contrasenaNueva) {

    CambiosPerfil aCambios() {
        return new CambiosPerfil(nombre, correo, contrasenaActual, contrasenaNueva);
    }
}
