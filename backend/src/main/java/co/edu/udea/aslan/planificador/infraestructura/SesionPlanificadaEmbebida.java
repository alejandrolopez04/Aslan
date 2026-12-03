package co.edu.udea.aslan.planificador.infraestructura;

import co.edu.udea.aslan.planificador.dominio.EstadoSesionPlan;
import co.edu.udea.aslan.planificador.dominio.SesionPlanificada;
import co.edu.udea.aslan.planificador.dominio.TipoSesionPlan;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Embeddable
class SesionPlanificadaEmbebida {

    @Column(nullable = false)
    private UUID id;

    @Column(name = "materia_id", nullable = false)
    private UUID materiaId;

    @Column(name = "tema_id", nullable = false)
    private UUID temaId;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime hora;

    @Column(name = "duracion_min", nullable = false)
    private int duracionMin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoSesionPlan tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EstadoSesionPlan estado;

    protected SesionPlanificadaEmbebida() {
    }

    static SesionPlanificadaEmbebida desde(SesionPlanificada sesion) {
        SesionPlanificadaEmbebida embebida = new SesionPlanificadaEmbebida();
        embebida.id = sesion.getId();
        embebida.materiaId = sesion.getMateriaId();
        embebida.temaId = sesion.getTemaId();
        embebida.fecha = sesion.getFecha();
        embebida.hora = sesion.getHora();
        embebida.duracionMin = sesion.getDuracionMin();
        embebida.tipo = sesion.getTipo();
        embebida.estado = sesion.getEstado();
        return embebida;
    }

    SesionPlanificada aDominio() {
        return new SesionPlanificada(id, materiaId, temaId, fecha, hora, duracionMin, tipo, estado);
    }
}
