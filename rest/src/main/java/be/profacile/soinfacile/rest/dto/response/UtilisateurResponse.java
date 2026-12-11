package be.profacile.soinfacile.rest.dto.response;

import be.profacile.soinfacile.domain.model.RoleUtilisateur;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record UtilisateurResponse(
        Long id,
        String email,
        String telephone,
        RoleUtilisateur role
) {}
