package be.profacile.soinfacile.rest.dto.response;



import java.util.List;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record TypeSoinResponse(
        Long id,
        String libelle,
        boolean prescriptionRequise,
        int dureeMinutes,
        List<Long> professionIds
) {}
