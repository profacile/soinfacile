package be.profacile.soinfacile.domain.dto.request;

import java.util.Set;

/** DTO d’entrée partagé par le contrôleur REST et le service. */
public record CreationTypeSoinRequest(String libelle, Boolean prescriptionRequise, Integer dureeMinutes, Set<Long> professionIds) {
}
