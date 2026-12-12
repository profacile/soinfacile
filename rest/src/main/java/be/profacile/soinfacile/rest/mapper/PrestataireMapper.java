package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.rest.dto.response.PrestataireResponse;

import org.springframework.stereotype.Component;

/** Mapping pur entité → profil limité : aucune donnée de compte (email, hash) n'est exposée. */
@Component
public class PrestataireMapper {

    public PrestataireResponse toResponse(Prestataire prestataire) {
        if (prestataire == null) throw new IllegalArgumentException("Prestataire requis");
        String profession =
                prestataire.getProfession() == null
                        ? null
                        : prestataire.getProfession().getLibelle();
        String statut =
                prestataire.getStatutCompte() == null ? null : prestataire.getStatutCompte().name();
        return new PrestataireResponse(
                prestataire.getId(),
                prestataire.getNom(),
                prestataire.getPrenom(),
                profession,
                statut);
    }
}
