package co.edu.udea.aslan.planificador.dominio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Fabricación pura: reparte los temas pendientes y los repasos de la semana en los días que no han pasado.
 */
public class GeneradorPlan {

    static final int MAXIMO_SESIONES_ESTUDIO = 6;
    static final int MAXIMO_REPASOS = 4;
    static final int DURACION_MAXIMA_REPASO = 20;
    static final int DESCANSO_ENTRE_SESIONES = 10;
    static final LocalTime HORA_REPASOS = LocalTime.of(19, 0);
    static final LocalTime INICIO_JORNADA = LocalTime.of(7, 0);
    static final int FIN_JORNADA = 24 * 60;
    static final List<LocalTime> HORARIOS_POR_DEFECTO = List.of(LocalTime.of(18, 0), LocalTime.of(19, 0),
            LocalTime.of(18, 0), LocalTime.of(19, 0), LocalTime.of(17, 0), LocalTime.of(10, 0), LocalTime.of(10, 0));

    public Optional<PlanSemanal> generar(ContextoPlan contexto, List<TemaPlanificable> temas, List<Repaso> repasos) {
        LocalDate hoy = contexto.hoy();
        LocalDate inicio = PlanSemanal.inicioDeSemana(hoy);
        LocalDate fin = inicio.plusDays(PlanSemanal.DIAS_POR_SEMANA - 1L);
        List<TemaPlanificable> elegidos = temas.stream()
                .sorted(Comparator.comparingInt((TemaPlanificable tema) -> tema.peso(hoy)).reversed())
                .limit(MAXIMO_SESIONES_ESTUDIO)
                .toList();
        List<Repaso> repasosSemana = repasos.stream()
                .filter(repaso -> repaso.venceHasta(fin))
                .sorted(Comparator.comparing(Repaso::getFechaProgramada))
                .limit(MAXIMO_REPASOS)
                .toList();
        if (elegidos.isEmpty() && repasosSemana.isEmpty()) {
            return Optional.empty();
        }

        List<LocalDate> diasDisponibles = hoy.datesUntil(fin.plusDays(1)).toList();
        List<SesionPlanificada> propuestas = new ArrayList<>();
        for (int i = 0; i < elegidos.size(); i++) {
            TemaPlanificable tema = elegidos.get(i);
            LocalDate dia = diasDisponibles.get(i % diasDisponibles.size());
            propuestas.add(SesionPlanificada.proponer(tema.materiaId(), tema.temaId(), dia,
                    horaPara(dia, contexto), contexto.duracionMin(), TipoSesionPlan.ESTUDIO));
        }
        repasosSemana.forEach(repaso -> propuestas.add(SesionPlanificada.proponer(repaso.getMateriaId(),
                repaso.getTemaId(), repaso.getFechaProgramada().isBefore(hoy) ? hoy : repaso.getFechaProgramada(),
                HORA_REPASOS, Math.min(DURACION_MAXIMA_REPASO, contexto.duracionMin()), TipoSesionPlan.REPASO)));

        return Optional.of(new PlanSemanal(UUID.randomUUID(), contexto.estudianteId(), inicio, contexto.ahora(),
                sinCruces(propuestas)));
    }

    private static LocalTime horaPara(LocalDate dia, ContextoPlan contexto) {
        return contexto.getHoraProductiva()
                .orElse(HORARIOS_POR_DEFECTO.get(dia.getDayOfWeek().getValue() - 1));
    }

    private static List<SesionPlanificada> sinCruces(List<SesionPlanificada> propuestas) {
        List<SesionPlanificada> ubicadas = new ArrayList<>();
        propuestas.stream()
                .sorted(Comparator.comparing(SesionPlanificada::getFecha).thenComparing(SesionPlanificada::getHora))
                .forEach(sesion -> ubicadas.add(new SesionPlanificada(sesion.getId(), sesion.getMateriaId(),
                        sesion.getTemaId(), sesion.getFecha(), horaLibre(ubicadas, sesion), sesion.getDuracionMin(),
                        sesion.getTipo(), sesion.getEstado())));
        return ubicadas;
    }

    private static LocalTime horaLibre(List<SesionPlanificada> ubicadas, SesionPlanificada sesion) {
        int inicio = SesionPlanificada.minutoDelDia(sesion.getHora());
        boolean reiniciada = false;
        while (true) {
            int candidato = inicio;
            Optional<SesionPlanificada> cruce = ubicadas.stream()
                    .filter(otra -> otra.seCruzaCon(sesion.getFecha(), aHora(candidato), sesion.getDuracionMin()))
                    .findFirst();
            if (cruce.isEmpty() && inicio + sesion.getDuracionMin() <= FIN_JORNADA) {
                return aHora(inicio);
            }
            inicio = cruce.map(otra -> otra.minutoDeFin() + DESCANSO_ENTRE_SESIONES).orElse(FIN_JORNADA);
            if (inicio + sesion.getDuracionMin() > FIN_JORNADA) {
                if (reiniciada) {
                    return sesion.getHora();
                }
                reiniciada = true;
                inicio = SesionPlanificada.minutoDelDia(INICIO_JORNADA);
            }
        }
    }

    private static LocalTime aHora(int minutoDelDia) {
        return LocalTime.of(minutoDelDia / 60, minutoDelDia % 60);
    }
}
