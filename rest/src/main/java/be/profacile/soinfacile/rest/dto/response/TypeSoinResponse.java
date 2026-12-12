package be.profacile.soinfacile.rest.dto.response;

import java.util.List;

/** Réponse HTTP : type de soin du catalogue avec les professions autorisées. */
public record TypeSoinResponse(
        Long id,
        String libelle,
        int dureeMinutes,
        boolean prescriptionRequise,
        List<ProfessionResponse> professions
) {}
