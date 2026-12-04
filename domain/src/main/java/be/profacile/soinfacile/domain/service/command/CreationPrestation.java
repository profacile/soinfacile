package be.profacile.soinfacile.domain.service.command;

import java.time.LocalDateTime;

/** Données métier : le mapper REST construit cette commande après validation HTTP. */
public record CreationPrestation(Long prestataireId, Long typeSoinId, LocalDateTime dateHeure, String remarques, CreationPrescriptionFictive prescription) {
}
