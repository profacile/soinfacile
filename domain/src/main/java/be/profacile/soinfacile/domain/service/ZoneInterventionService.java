package be.profacile.soinfacile.domain.service;

import be.profacile.soinfacile.domain.model.ZoneIntervention;
import java.util.List;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface ZoneInterventionService {

    /** Association couvrir / périmètre du prestataire. */
    List<ZoneIntervention> rechercherMesZones(String emailAuthentifie);

    /** UC gérer son périmètre / relation prestataire. */
    ZoneIntervention ajouterMaZone(String codePostal, String emailAuthentifie);
}
