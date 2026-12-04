package be.profacile.soinfacile.rest.dto.request;

import java.time.LocalDateTime;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationPrestationRequest(Long prestataireId, Long typeSoinId, LocalDateTime dateHeure, String remarques, CreationPrescriptionFictiveRequest prescription) {
}
