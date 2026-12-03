package co.edu.udea.aslan.tablero.api;

import co.edu.udea.aslan.materias.aplicacion.ProgresoMateria;
import co.edu.udea.aslan.tablero.aplicacion.Tablero;
import co.edu.udea.aslan.tablero.dominio.ActividadDiaria;
import co.edu.udea.aslan.tablero.dominio.PuntoTendencia;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record RespuestaTableroDto(boolean hayActividad, List<Punto> concentracionSemanal,
                                  List<Punto> concentracionMensual, List<AvanceMateria> materias,
                                  int sesionesPlanificadas, int sesionesRealizadas, int rachaActual, int rachaMaxima,
                                  int minutosSemana, List<Actividad> actividad) {

    public record Punto(String etiqueta, int valor) {
        static Punto desde(PuntoTendencia punto) {
            return new Punto(punto.etiqueta(), punto.valor());
        }
    }

    public record AvanceMateria(UUID materiaId, String nombre, int progreso, int temas, long vencidos,
                                boolean critica) {
        static AvanceMateria desde(ProgresoMateria materia) {
            return new AvanceMateria(materia.materiaId(), materia.nombre(), (int) Math.round(materia.progreso() * 100),
                    materia.temas(), materia.vencidos(), materia.critica());
        }
    }

    public record Actividad(LocalDate fecha, int minutos, int sesiones, int pausas, Integer concentracion) {
        static Actividad desde(ActividadDiaria dia) {
            return new Actividad(dia.dia(), dia.minutos(), dia.sesiones(), dia.pausas(), dia.concentracion());
        }
    }

    static RespuestaTableroDto desde(Tablero tablero) {
        return new RespuestaTableroDto(tablero.hayActividad(),
                tablero.concentracionSemanal().stream().map(Punto::desde).toList(),
                tablero.concentracionMensual().stream().map(Punto::desde).toList(),
                tablero.materias().stream().map(AvanceMateria::desde).toList(),
                tablero.plan().planificadas(), tablero.plan().realizadas(), tablero.racha().actual(),
                tablero.racha().maxima(), tablero.minutosSemana(),
                tablero.actividad().stream().map(Actividad::desde).toList());
    }
}
