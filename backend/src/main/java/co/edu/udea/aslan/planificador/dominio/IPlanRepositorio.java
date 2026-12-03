package co.edu.udea.aslan.planificador.dominio;

import co.edu.udea.aslan.shared.dominio.IRepositorio;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IPlanRepositorio extends IRepositorio<PlanSemanal> {

    Optional<PlanSemanal> buscarPorSemana(UUID estudianteId, LocalDate inicioSemana);

    List<PlanSemanal> listarPorEstudiante(UUID estudianteId);
}
