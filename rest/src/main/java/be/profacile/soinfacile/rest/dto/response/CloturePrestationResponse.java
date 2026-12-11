package be.profacile.soinfacile.rest.dto.response;

/** Réponse privée de clôture ; aucune note clinique dans les listes de planning. */
public record CloturePrestationResponse(
        Long id,
        be.profacile.soinfacile.domain.model.StatutPrestation statut,
        String notePassage) {}
