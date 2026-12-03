package co.edu.udea.aslan.sesiones.dominio;

import co.edu.udea.aslan.shared.dominio.IRepositorio;

import java.util.List;
import java.util.UUID;

public interface IRegistroSesionRepositorio extends IRepositorio<RegistroSesion> {

    List<RegistroSesion> listarPorEstudiante(UUID estudianteId);
}
