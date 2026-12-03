package co.edu.udea.aslan.usuarios.api;

import co.edu.udea.aslan.usuarios.aplicacion.Perfil;

import java.util.UUID;

public record RespuestaPerfilDto(UUID id, String nombre, String correo) {

    static RespuestaPerfilDto desde(Perfil perfil) {
        return new RespuestaPerfilDto(perfil.id(), perfil.nombre(), perfil.correo());
    }
}
