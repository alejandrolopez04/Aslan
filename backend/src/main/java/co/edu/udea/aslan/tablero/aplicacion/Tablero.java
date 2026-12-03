package co.edu.udea.aslan.tablero.aplicacion;

import co.edu.udea.aslan.materias.aplicacion.ProgresoMateria;
import co.edu.udea.aslan.planificador.aplicacion.ResumenPlan;
import co.edu.udea.aslan.sesiones.aplicacion.RachaConsultada;
import co.edu.udea.aslan.tablero.dominio.ActividadDiaria;
import co.edu.udea.aslan.tablero.dominio.PuntoTendencia;

import java.util.List;

public record Tablero(boolean hayActividad, List<PuntoTendencia> concentracionSemanal,
                      List<PuntoTendencia> concentracionMensual, List<ProgresoMateria> materias, ResumenPlan plan,
                      RachaConsultada racha, int minutosSemana, List<ActividadDiaria> actividad) {
}
