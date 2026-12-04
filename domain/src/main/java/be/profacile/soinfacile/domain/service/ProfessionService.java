package be.profacile.soinfacile.domain.service;

import be.profacile.soinfacile.domain.model.Profession;
import java.util.List;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface ProfessionService {

    /** UC consulter le référentiel professionnel. */
    List<Profession> rechercher();

    /** UC administration du référentiel / unicité. */
    Profession creer(String libelle, String emailAuthentifie);
}
