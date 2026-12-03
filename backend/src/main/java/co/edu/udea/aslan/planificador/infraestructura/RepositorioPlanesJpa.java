package co.edu.udea.aslan.planificador.infraestructura;

import co.edu.udea.aslan.planificador.dominio.IPlanRepositorio;
import co.edu.udea.aslan.planificador.dominio.PlanSemanal;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
class RepositorioPlanesJpa implements IPlanRepositorio {

    private final PlanSemanalJpaRepositorio jpa;

    RepositorioPlanesJpa(PlanSemanalJpaRepositorio jpa) {
        this.jpa = jpa;
    }

    @Override
    public void guardar(PlanSemanal plan) {
        jpa.save(PlanSemanalEntidad.desde(plan));
    }

    @Override
    public Optional<PlanSemanal> buscarPorId(UUID id) {
        return jpa.findById(id).map(PlanSemanalEntidad::aDominio);
    }

    @Override
    public List<PlanSemanal> listar() {
        return jpa.findAll().stream().map(PlanSemanalEntidad::aDominio).toList();
    }

    @Override
    public void eliminar(UUID id) {
        jpa.deleteById(id);
    }

    @Override
    public Optional<PlanSemanal> buscarPorSemana(UUID estudianteId, LocalDate inicioSemana) {
        return jpa.findByEstudianteIdAndInicioSemana(estudianteId, inicioSemana).map(PlanSemanalEntidad::aDominio);
    }

    @Override
    public List<PlanSemanal> listarPorEstudiante(UUID estudianteId) {
        return jpa.findByEstudianteId(estudianteId).stream().map(PlanSemanalEntidad::aDominio).toList();
    }
}
