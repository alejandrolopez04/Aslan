package co.edu.udea.aslan.planificador.api;

import co.edu.udea.aslan.planificador.aplicacion.ResultadoCalificacion;

public record RespuestaCalificacionDto(RespuestaRepasoDto completado, RespuestaRepasoDto siguiente) {

    static RespuestaCalificacionDto desde(ResultadoCalificacion resultado) {
        return new RespuestaCalificacionDto(RespuestaRepasoDto.desde(resultado.completado()),
                RespuestaRepasoDto.desde(resultado.siguiente()));
    }
}
