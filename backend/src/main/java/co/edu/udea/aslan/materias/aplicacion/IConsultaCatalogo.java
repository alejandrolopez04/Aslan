package co.edu.udea.aslan.materias.aplicacion;

import java.util.List;
import java.util.UUID;

public interface IConsultaCatalogo {

    List<TemaResumen> listarTemas(UUID estudianteId);
}
