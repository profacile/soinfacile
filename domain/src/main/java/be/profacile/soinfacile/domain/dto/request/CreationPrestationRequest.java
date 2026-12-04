package be.profacile.soinfacile.domain.dto.request;

import java.time.LocalDateTime;

/** DTO d’entrée partagé par le contrôleur REST et le service. */
public record CreationPrestationRequest(Long prestataireId, Long typeSoinId, LocalDateTime dateHeure, String remarques, CreationPrescriptionFictiveRequest prescription) {
}
