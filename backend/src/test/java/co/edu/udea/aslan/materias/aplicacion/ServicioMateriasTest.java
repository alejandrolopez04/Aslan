package co.edu.udea.aslan.materias.aplicacion;

import co.edu.udea.aslan.materias.dominio.IMateriaRepositorio;
import co.edu.udea.aslan.materias.dominio.Materia;
import co.edu.udea.aslan.materias.dominio.MateriaDuplicadaException;
import co.edu.udea.aslan.materias.dominio.MateriaNoEncontradaException;
import co.edu.udea.aslan.materias.dominio.NombreObligatorioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServicioMateriasTest {

    private final UUID estudiante = UUID.randomUUID();

    @Mock
    private IMateriaRepositorio materias;

    private ServicioMaterias servicio;

    @BeforeEach
    void preparar() {
        servicio = new ServicioMaterias(materias);
    }

    @Test
    void crearMateriaExitosamente() {
        when(materias.existeNombre(estudiante, "Física")).thenReturn(false);

        Materia materia = servicio.crearMateria(estudiante, "Física", "blue", "science", false);

        verify(materias).guardar(materia);
        assertThat(materia.getNombre()).isEqualTo("Física");
    }

    @Test
    void nombreDuplicadoAdvierteAntesDeGuardar() {
        when(materias.existeNombre(estudiante, "Física")).thenReturn(true);

        assertThatThrownBy(() -> servicio.crearMateria(estudiante, "Física", "blue", "science", false))
                .isInstanceOf(MateriaDuplicadaException.class);
        verify(materias, never()).guardar(any());
    }

    @Test
    void nombreDuplicadoConfirmadoSeGuarda() {
        Materia materia = servicio.crearMateria(estudiante, "Física", "blue", "science", true);

        verify(materias).guardar(materia);
    }

    @Test
    void nombreVacioNoConsultaNiGuarda() {
        assertThatThrownBy(() -> servicio.crearMateria(estudiante, "", "blue", "science", false))
                .isInstanceOf(NombreObligatorioException.class);
        verify(materias, never()).guardar(any());
    }

    @Test
    void hu14EditarMateriaGuardaLosCambios() {
        Materia materia = existente();

        Materia editada = servicio.editarMateria(estudiante, materia.getId(), "Física II", "red", "book");

        assertThat(editada.getNombre()).isEqualTo("Física II");
        verify(materias).guardar(materia);
    }

    @Test
    void hu14ArchivarYReactivarMateria() {
        Materia materia = existente();

        assertThat(servicio.archivarMateria(estudiante, materia.getId()).isArchivada()).isTrue();
        assertThat(servicio.reactivarMateria(estudiante, materia.getId()).isArchivada()).isFalse();
    }

    @Test
    void hu14NoSePuedeEditarLaMateriaDeOtroEstudiante() {
        Materia ajena = Materia.crear(UUID.randomUUID(), "Física", "blue", "science");
        when(materias.buscarPorId(ajena.getId())).thenReturn(Optional.of(ajena));

        assertThatThrownBy(() -> servicio.archivarMateria(estudiante, ajena.getId()))
                .isInstanceOf(MateriaNoEncontradaException.class);
        verify(materias, never()).guardar(any());
    }

    private Materia existente() {
        Materia materia = Materia.crear(estudiante, "Física", "blue", "science");
        when(materias.buscarPorId(materia.getId())).thenReturn(Optional.of(materia));
        return materia;
    }
}
