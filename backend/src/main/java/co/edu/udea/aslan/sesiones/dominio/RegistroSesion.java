package co.edu.udea.aslan.sesiones.dominio;

import java.time.Instant;
import java.util.UUID;

public record RegistroSesion(UUID sesionId, UUID estudianteId, UUID materiaId, UUID temaId, TipoSonido ambiente,
                             Instant fecha, int duracionEfectivaMin, int ciclosCompletados, boolean completada,
                             int pausas) {

    private static final double SEGUNDOS_POR_MINUTO = 60.0;
    static final int CONCENTRACION_MAXIMA = 100;
    static final int PENALIZACION_POR_PAUSA = 15;
    static final int PENALIZACION_SESION_INCOMPLETA = 10;

    public static RegistroSesion desde(SesionEstudio sesion) {
        return new RegistroSesion(sesion.getId(), sesion.getEstudianteId(), sesion.getMateriaId(),
                sesion.getTemaId(), sesion.getAmbiente().orElse(null), sesion.getFin().orElseThrow(),
                (int) Math.round(sesion.segundosDeEstudio() / SEGUNDOS_POR_MINUTO), sesion.ciclosCompletados(),
                sesion.getEstado() == EstadoSesion.FINALIZADA, sesion.getPausas().size());
    }

    public int indiceConcentracion() {
        int penalizacion = pausas * PENALIZACION_POR_PAUSA + (completada ? 0 : PENALIZACION_SESION_INCOMPLETA);
        return Math.max(0, CONCENTRACION_MAXIMA - penalizacion);
    }
}
