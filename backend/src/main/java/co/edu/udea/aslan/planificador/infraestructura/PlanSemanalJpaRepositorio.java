package co.edu.udea.aslan.planificador.infraestructura;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface PlanSemanalJpaRepositorio extends JpaRepository<PlanSemanalEntidad, UUID> {

    Optional<PlanSemanalEntidad> findByEstudianteIdAndInicioSemana(UUID estudianteId, LocalDate inicioSemana);

    List<PlanSemanalEntidad> findByEstudianteId(UUID estudianteId);
}
