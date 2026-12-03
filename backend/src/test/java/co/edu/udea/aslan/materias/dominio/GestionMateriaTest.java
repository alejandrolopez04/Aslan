package co.edu.udea.aslan.materias.dominio;

import java.time.LocalDate;
import java.util.UUID;


class GestionMateriaTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 2);

    private final Materia materia = Materia.crear(UUID.randomUUID(), "Física", "blue", "science");
}
