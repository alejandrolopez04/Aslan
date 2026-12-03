package co.edu.udea.aslan.planificador.dominio;

/**
 * SuperMemo 2 con la escala de 1 a 5 del front. Una calificación de 1 o 2 reinicia la secuencia.
 */
public class AlgoritmoSM2 implements IAlgoritmoRepaso {

    static final double FACTOR_INICIAL = 2.5;
    static final double FACTOR_MINIMO = 1.3;
    static final int CALIFICACION_MAXIMA = 5;
    static final int CALIFICACION_APROBATORIA = 3;
    static final int PRIMER_INTERVALO = 1;
    static final int SEGUNDO_INTERVALO = 6;

    @Override
    public IntervaloRepaso inicial() {
        return new IntervaloRepaso(PRIMER_INTERVALO, FACTOR_INICIAL, 1);
    }

    @Override
    public IntervaloRepaso siguiente(IntervaloRepaso actual, int calificacion) {
        double factor = ajustarFactor(actual.factorFacilidad(), calificacion);
        if (calificacion < CALIFICACION_APROBATORIA) {
            return new IntervaloRepaso(PRIMER_INTERVALO, factor, 1);
        }
        int dias = actual.repeticion() <= 1
                ? SEGUNDO_INTERVALO
                : Math.max(PRIMER_INTERVALO, (int) Math.round(actual.dias() * factor));
        return new IntervaloRepaso(dias, factor, actual.repeticion() + 1);
    }

    private static double ajustarFactor(double factor, int calificacion) {
        int distancia = CALIFICACION_MAXIMA - calificacion;
        double ajustado = factor + 0.1 - distancia * (0.08 + distancia * 0.02);
        return Math.round(Math.max(FACTOR_MINIMO, ajustado) * 100) / 100.0;
    }
}
