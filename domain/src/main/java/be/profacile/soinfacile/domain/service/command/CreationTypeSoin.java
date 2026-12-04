package be.profacile.soinfacile.domain.service.command;

import java.util.Set;

/** Données métier : le mapper REST construit cette commande après validation HTTP. */
public record CreationTypeSoin(String libelle, Boolean prescriptionRequise, Integer dureeMinutes, Set<Long> professionIds) {
}
