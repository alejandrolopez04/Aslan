package co.edu.udea.aslan.planificador.aplicacion;

import co.edu.udea.aslan.planificador.dominio.Repaso;

public record RepasoConsultado(Repaso repaso, String materia, String tema) {

    static RepasoConsultado de(Repaso repaso, NombresCatalogo nombres) {
        return new RepasoConsultado(repaso, nombres.materia(repaso.getMateriaId()), nombres.tema(repaso.getTemaId()));
    }
}
