package co.edu.udea.aslan.planificador.aplicacion;

import java.util.UUID;

public interface IConsultaPlan {

    ResumenPlan resumirSemanaActual(UUID estudianteId);
}
