package be.profacile.soinfacile.rest.dto.response;

/** Réponse HTTP : profession du référentiel (identifiant et libellé uniquement). */
public record ProfessionResponse(
        Long id,
        String libelle
) {}
