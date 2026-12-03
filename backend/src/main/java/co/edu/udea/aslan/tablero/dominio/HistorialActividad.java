package co.edu.udea.aslan.tablero.dominio;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.stream.IntStream;

/**
 * Experto en información sobre las sesiones registradas: calcula tendencias y actividad por día.
 */
public class HistorialActividad {

    static final int DIAS_POR_SEMANA = 7;
    static final int SEMANAS_POR_MES = 4;
    private static final Map<DayOfWeek, String> INICIAL_DEL_DIA = Map.of(
            DayOfWeek.MONDAY, "L", DayOfWeek.TUESDAY, "M", DayOfWeek.WEDNESDAY, "X", DayOfWeek.THURSDAY, "J",
            DayOfWeek.FRIDAY, "V", DayOfWeek.SATURDAY, "S", DayOfWeek.SUNDAY, "D");

    private final List<RegistroActividad> registros;
    private final LocalDate hoy;

    public HistorialActividad(List<RegistroActividad> registros, LocalDate hoy) {
        this.registros = List.copyOf(registros);
        this.hoy = Objects.requireNonNull(hoy);
    }

    public boolean hayActividad() {
        return !registros.isEmpty();
    }

    public List<PuntoTendencia> tendenciaSemanal() {
        return hoy.minusDays(DIAS_POR_SEMANA - 1L).datesUntil(hoy.plusDays(1))
                .flatMap(dia -> promedioConcentracion(dia, dia)
                        .map(valor -> new PuntoTendencia(INICIAL_DEL_DIA.get(dia.getDayOfWeek()), valor)).stream())
                .toList();
    }

    public List<PuntoTendencia> tendenciaMensual() {
        return IntStream.range(0, SEMANAS_POR_MES)
                .boxed()
                .flatMap(semana -> {
                    LocalDate fin = hoy.minusDays((long) DIAS_POR_SEMANA * (SEMANAS_POR_MES - 1 - semana));
                    return promedioConcentracion(fin.minusDays(DIAS_POR_SEMANA - 1L), fin)
                            .map(valor -> new PuntoTendencia("S" + (semana + 1), valor)).stream();
                })
                .toList();
    }

    public List<ActividadDiaria> actividadDeLosUltimosDias(int dias) {
        return hoy.minusDays(dias - 1L).datesUntil(hoy.plusDays(1)).map(this::actividadDel).toList();
    }

    public int minutosDesde(LocalDate inicio) {
        return delPeriodo(inicio, hoy).stream().mapToInt(RegistroActividad::minutos).sum();
    }

    private ActividadDiaria actividadDel(LocalDate dia) {
        List<RegistroActividad> delDia = delPeriodo(dia, dia);
        return new ActividadDiaria(dia, delDia.stream().mapToInt(RegistroActividad::minutos).sum(), delDia.size(),
                delDia.stream().mapToInt(RegistroActividad::pausas).sum(),
                promedioConcentracion(dia, dia).orElse(null));
    }

    private Optional<Integer> promedioConcentracion(LocalDate desde, LocalDate hasta) {
        OptionalDouble promedio = delPeriodo(desde, hasta).stream()
                .mapToInt(RegistroActividad::concentracion).average();
        return promedio.isPresent() ? Optional.of((int) Math.round(promedio.getAsDouble())) : Optional.empty();
    }

    private List<RegistroActividad> delPeriodo(LocalDate desde, LocalDate hasta) {
        return registros.stream()
                .filter(registro -> !registro.dia().isBefore(desde) && !registro.dia().isAfter(hasta))
                .toList();
    }
}
