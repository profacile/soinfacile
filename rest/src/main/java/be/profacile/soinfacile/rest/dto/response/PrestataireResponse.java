package be.profacile.soinfacile.rest.dto.response;

/**
 * Réponse HTTP : profil public limité d'un prestataire (ni email, ni mot de passe, ni numéro
 * professionnel).
 */
public record PrestataireResponse(
        Long id,
        String nom,
        String prenom,
        String profession,
        String statutCompte
) {}
