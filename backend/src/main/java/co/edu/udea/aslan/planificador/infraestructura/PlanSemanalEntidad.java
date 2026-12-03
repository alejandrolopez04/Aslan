package co.edu.udea.aslan.planificador.infraestructura;

import co.edu.udea.aslan.planificador.dominio.PlanSemanal;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "planes_semanales")
class PlanSemanalEntidad {

    @Id
    private UUID id;

    @Column(name = "estudiante_id", nullable = false)
    private UUID estudianteId;

    @Column(name = "inicio_semana", nullable = false)
    private LocalDate inicioSemana;

    @Column(name = "generado_en", nullable = false)
    private Instant generadoEn;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "sesiones_planificadas", joinColumns = @JoinColumn(name = "plan_id"))
    @OrderColumn(name = "posicion")
    private List<SesionPlanificadaEmbebida> sesiones = new ArrayList<>();

    protected PlanSemanalEntidad() {
    }

    static PlanSemanalEntidad desde(PlanSemanal plan) {
        PlanSemanalEntidad entidad = new PlanSemanalEntidad();
        entidad.id = plan.getId();
        entidad.estudianteId = plan.getEstudianteId();
        entidad.inicioSemana = plan.getInicioSemana();
        entidad.generadoEn = plan.getGeneradoEn();
        entidad.sesiones = new ArrayList<>(plan.getSesiones().stream().map(SesionPlanificadaEmbebida::desde).toList());
        return entidad;
    }

    PlanSemanal aDominio() {
        return new PlanSemanal(id, estudianteId, inicioSemana, generadoEn,
                sesiones.stream().map(SesionPlanificadaEmbebida::aDominio).toList());
    }
}
