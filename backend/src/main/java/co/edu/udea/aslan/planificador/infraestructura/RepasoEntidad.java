package co.edu.udea.aslan.planificador.infraestructura;

import co.edu.udea.aslan.planificador.dominio.EstadoRepaso;
import co.edu.udea.aslan.planificador.dominio.IntervaloRepaso;
import co.edu.udea.aslan.planificador.dominio.Repaso;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "repasos")
class RepasoEntidad {

    @Id
    private UUID id;

    @Column(name = "estudiante_id", nullable = false)
    private UUID estudianteId;

    @Column(name = "materia_id", nullable = false)
    private UUID materiaId;

    @Column(name = "tema_id", nullable = false)
    private UUID temaId;

    @Column(name = "fecha_programada", nullable = false)
    private LocalDate fechaProgramada;

    @Column(name = "intervalo_dias", nullable = false)
    private int intervaloDias;

    @Column(name = "factor_facilidad", nullable = false)
    private double factorFacilidad;

    @Column(nullable = false)
    private int repeticion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private EstadoRepaso estado;

    private Integer calificacion;

    @Column(name = "fecha_realizacion")
    private LocalDate fechaRealizacion;

    protected RepasoEntidad() {
    }

    static RepasoEntidad desde(Repaso repaso) {
        RepasoEntidad entidad = new RepasoEntidad();
        entidad.id = repaso.getId();
        entidad.estudianteId = repaso.getEstudianteId();
        entidad.materiaId = repaso.getMateriaId();
        entidad.temaId = repaso.getTemaId();
        entidad.fechaProgramada = repaso.getFechaProgramada();
        entidad.intervaloDias = repaso.getIntervalo().dias();
        entidad.factorFacilidad = repaso.getIntervalo().factorFacilidad();
        entidad.repeticion = repaso.getIntervalo().repeticion();
        entidad.estado = repaso.getEstado();
        entidad.calificacion = repaso.getCalificacion().orElse(null);
        entidad.fechaRealizacion = repaso.getFechaRealizacion().orElse(null);
        return entidad;
    }

    Repaso aDominio() {
        return new Repaso(id, estudianteId, materiaId, temaId, fechaProgramada,
                new IntervaloRepaso(intervaloDias, factorFacilidad, repeticion), estado, calificacion,
                fechaRealizacion);
    }
}
