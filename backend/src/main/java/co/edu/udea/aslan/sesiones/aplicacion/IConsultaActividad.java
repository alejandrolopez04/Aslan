package co.edu.udea.aslan.sesiones.aplicacion;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface IConsultaActividad {

    List<ActividadSesion> listarActividad(UUID estudianteId);

    RachaConsultada consultarRacha(UUID estudianteId, LocalDate hoy);
}
