package co.edu.udea.aslan.sesiones.infraestructura;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface RegistroSesionJpaRepositorio extends JpaRepository<RegistroSesionEntidad, UUID> {

    List<RegistroSesionEntidad> findByEstudianteIdOrderByFechaAsc(UUID estudianteId);
}
