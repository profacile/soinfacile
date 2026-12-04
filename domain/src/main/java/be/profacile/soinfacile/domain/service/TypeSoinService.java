package be.profacile.soinfacile.domain.service;

import be.profacile.soinfacile.domain.model.TypeSoin;
import java.util.List;
import be.profacile.soinfacile.domain.dto.request.CreationTypeSoinRequest;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface TypeSoinService {

    /** UC consulter les types de soins. */
    List<TypeSoin> rechercher();

    /** UC gérer les soins / association professions autorisées. */
    TypeSoin creer(CreationTypeSoinRequest request, String emailAuthentifie);
}
