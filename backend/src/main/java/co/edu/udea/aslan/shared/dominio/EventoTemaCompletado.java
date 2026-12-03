package co.edu.udea.aslan.shared.dominio;

import java.util.UUID;

public record EventoTemaCompletado(UUID estudianteId, UUID materiaId, UUID temaId) {
}
