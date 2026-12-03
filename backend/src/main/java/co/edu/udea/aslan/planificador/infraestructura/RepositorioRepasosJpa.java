package co.edu.udea.aslan.planificador.infraestructura;

import co.edu.udea.aslan.planificador.dominio.IRepasoRepositorio;
import co.edu.udea.aslan.planificador.dominio.Repaso;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
class RepositorioRepasosJpa implements IRepasoRepositorio {

    private final RepasoJpaRepositorio jpa;

    RepositorioRepasosJpa(RepasoJpaRepositorio jpa) {
        this.jpa = jpa;
    }

    @Override
    public void guardar(Repaso repaso) {
        jpa.save(RepasoEntidad.desde(repaso));
    }

    @Override
    public Optional<Repaso> buscarPorId(UUID id) {
        return jpa.findById(id).map(RepasoEntidad::aDominio);
    }

    @Override
    public List<Repaso> listar() {
        return jpa.findAll().stream().map(RepasoEntidad::aDominio).toList();
    }

    @Override
    public void eliminar(UUID id) {
        jpa.deleteById(id);
    }

    @Override
    public List<Repaso> listarPorEstudiante(UUID estudianteId) {
        return jpa.findByEstudianteId(estudianteId).stream().map(RepasoEntidad::aDominio).toList();
    }

    @Override
    public boolean existeParaTema(UUID temaId) {
        return jpa.existsByTemaId(temaId);
    }

    @Override
    public List<Repaso> listarPorTema(UUID temaId) {
        return jpa.findByTemaId(temaId).stream().map(RepasoEntidad::aDominio).toList();
    }
}
