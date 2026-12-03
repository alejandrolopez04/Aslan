package co.edu.udea.aslan.planificador.dominio;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AlgoritmoSM2Test {

    private final AlgoritmoSM2 algoritmo = new AlgoritmoSM2();

    @Test
    void elIntervaloInicialEsDeUnDiaConFactorDosPuntoCinco() {
        assertThat(algoritmo.inicial()).isEqualTo(new IntervaloRepaso(1, 2.5, 1));
    }

    @Test
    void elSegundoRepasoAprobadoEsASeisDias() {
        assertThat(algoritmo.siguiente(algoritmo.inicial(), 5)).isEqualTo(new IntervaloRepaso(6, 2.6, 2));
    }

    @Test
    void desdeElTercerRepasoElIntervaloSeMultiplicaPorElFactorActualizado() {
        IntervaloRepaso segundo = new IntervaloRepaso(6, 2.6, 2);

        assertThat(algoritmo.siguiente(segundo, 5)).isEqualTo(new IntervaloRepaso(16, 2.7, 3));
        assertThat(algoritmo.siguiente(segundo, 3)).isEqualTo(new IntervaloRepaso(15, 2.46, 3));
    }

    @Test
    void unaCalificacionBajaReiniciaElIntervaloYBajaElFactor() {
        IntervaloRepaso avanzado = new IntervaloRepaso(16, 2.7, 3);

        IntervaloRepaso conDos = algoritmo.siguiente(avanzado, 2);
        IntervaloRepaso conUno = algoritmo.siguiente(avanzado, 1);

        assertThat(conDos).isEqualTo(new IntervaloRepaso(1, 2.38, 1));
        assertThat(conUno.dias()).isEqualTo(1);
        assertThat(conUno.factorFacilidad()).isLessThan(conDos.factorFacilidad());
    }

    @Test
    void elFactorNuncaBajaDelMinimo() {
        assertThat(algoritmo.siguiente(new IntervaloRepaso(1, 1.3, 1), 1).factorFacilidad()).isEqualTo(1.3);
    }
}
