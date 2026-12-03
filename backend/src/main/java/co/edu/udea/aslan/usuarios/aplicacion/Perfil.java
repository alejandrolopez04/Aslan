package co.edu.udea.aslan.usuarios.aplicacion;

import java.util.UUID;

public record Perfil(UUID id, String nombre, String correo) {
}
