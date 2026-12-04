package be.profacile.soinfacile.domain.service;

import be.profacile.soinfacile.domain.model.Disponibilite;
import java.util.List;
import be.profacile.soinfacile.domain.dto.request.PlageDisponibiliteRequest;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface DisponibiliteService {

    /** UC disponibilités / activité de validation des créneaux. */
    List<Disponibilite> remplacerMesPlages(List<PlageDisponibiliteRequest> plages, String emailAuthentifie);
}
