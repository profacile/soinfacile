package be.profacile.soinfacile.domain.service;

import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.domain.model.Prestation;
import java.util.List;
import java.time.LocalDate;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface PrestataireService {

    /** UC rechercher un prestataire / soin et zone. */
    List<Prestataire> rechercher(Long typeSoinId, String codePostal, int page, int taille);

    /** UC planning du prestataire / périmètre propriétaire. */
    List<Prestation> consulterMonPlanning(LocalDate debut, LocalDate fin, String emailAuthentifie);
}
