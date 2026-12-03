package co.edu.udea.aslan.planificador.infraestructura;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface RepasoJpaRepositorio extends JpaRepository<RepasoEntidad, UUID> {

    List<RepasoEntidad> findByEstudianteId(UUID estudianteId);

    List<RepasoEntidad> findByTemaId(UUID temaId);

    boolean existsByTemaId(UUID temaId);
}
