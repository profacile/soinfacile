package be.profacile.soinfacile.rest.dto.request;

import java.util.Set;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationTypeSoinRequest(String libelle, Boolean prescriptionRequise, Integer dureeMinutes, Set<Long> professionIds) {
}
