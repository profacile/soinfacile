package be.profacile.soinfacile.rest.dto.response;



/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record PatientResponse(
        Long id,
        String nom,
        String prenom,
        String adresseSoins,
        String codePostal,
        String personneContact
) {}
