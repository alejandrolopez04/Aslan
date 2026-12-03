package co.edu.udea.aslan.materias.dominio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class Materia {

    static final double PROGRESO_CRITICO = 0.35;
    static final int TEMAS_PARA_EVALUAR_CRITICIDAD = 2;

    private final UUID id;
    private final UUID estudianteId;
    private String nombre;
    private String color;
    private String icono;
    private boolean archivada;
    private final List<Tema> temas;

    public Materia(UUID id, UUID estudianteId, String nombre, String color, String icono, boolean archivada,
                   List<Tema> temas) {
        this.id = Objects.requireNonNull(id);
        this.estudianteId = Objects.requireNonNull(estudianteId);
        this.nombre = NombreObligatorio.validar(nombre, "Ingresa un nombre para la materia.");
        this.color = Objects.requireNonNull(color);
        this.icono = Objects.requireNonNull(icono);
        this.archivada = archivada;
        this.temas = new ArrayList<>(temas);
    }

    public static Materia crear(UUID estudianteId, String nombre, String color, String icono) {
        return new Materia(UUID.randomUUID(), estudianteId, nombre, color, icono, false, List.of());
    }

    public void editar(String nuevoNombre, String nuevoColor, String nuevoIcono) {
        nombre = NombreObligatorio.validar(nuevoNombre, "Ingresa un nombre para la materia.");
        color = Objects.requireNonNull(nuevoColor);
        icono = Objects.requireNonNull(nuevoIcono);
    }

    public void archivar() {
        archivada = true;
    }

    public void reactivar() {
        archivada = false;
    }

    public void agregarTema(Tema tema) {
        temas.add(Objects.requireNonNull(tema));
    }

    public Tema eliminarTema(UUID temaId) {
        Tema tema = tema(temaId);
        temas.remove(tema);
        return tema;
    }

    public void verificarEliminacion(boolean confirmado) {
        long pendientes = temas.stream().filter(tema -> !tema.estaCompletado()).count();
        if (!confirmado && pendientes > 0) {
            throw new EliminacionRequiereConfirmacionException(pendientes);
        }
    }

    public double calcularProgreso() {
        if (temas.isEmpty()) {
            return 0;
        }
        return (double) temas.stream().filter(Tema::estaCompletado).count() / temas.size();
    }

    public long contarVencidos(LocalDate hoy) {
        return temas.stream().filter(tema -> tema.estaVencido(hoy)).count();
    }

    public long contarEnRiesgo(LocalDate hoy) {
        return temas.stream().filter(tema -> tema.estaEnRiesgo(hoy)).count();
    }

    public boolean estaEnEstadoCritico() {
        return temas.size() >= TEMAS_PARA_EVALUAR_CRITICIDAD && calcularProgreso() < PROGRESO_CRITICO;
    }

    public boolean perteneceA(UUID estudiante) {
        return estudianteId.equals(estudiante);
    }

    public Optional<Tema> buscarTema(UUID temaId) {
        return temas.stream().filter(tema -> tema.getId().equals(temaId)).findFirst();
    }

    public Tema tema(UUID temaId) {
        return buscarTema(temaId).orElseThrow(TemaNoEncontradoException::new);
    }

    public UUID getId() {
        return id;
    }

    public UUID getEstudianteId() {
        return estudianteId;
    }

    public String getNombre() {
        return nombre;
    }

    public String getColor() {
        return color;
    }

    public String getIcono() {
        return icono;
    }

    public boolean isArchivada() {
        return archivada;
    }

    public List<Tema> getTemas() {
        return List.copyOf(temas);
    }
}
