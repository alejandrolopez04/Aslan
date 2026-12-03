package co.edu.udea.aslan.planificador.dominio;

import co.edu.udea.aslan.shared.dominio.IRepositorio;

import java.util.List;
import java.util.UUID;

public interface IRepasoRepositorio extends IRepositorio<Repaso> {

    List<Repaso> listarPorEstudiante(UUID estudianteId);

    boolean existeParaTema(UUID temaId);

    List<Repaso> listarPorTema(UUID temaId);
}
