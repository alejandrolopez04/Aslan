package co.edu.udea.aslan.planificador.dominio;

public interface IAlgoritmoRepaso {

    IntervaloRepaso inicial();

    IntervaloRepaso siguiente(IntervaloRepaso actual, int calificacion);
}
