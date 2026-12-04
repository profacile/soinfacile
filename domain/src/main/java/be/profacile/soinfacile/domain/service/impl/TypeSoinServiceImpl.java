package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.model.TypeSoin;
import java.util.List;
import be.profacile.soinfacile.domain.dto.request.CreationTypeSoinRequest;
import be.profacile.soinfacile.domain.service.TypeSoinService;
import be.profacile.soinfacile.domain.repository.TypeSoinRepository;
import be.profacile.soinfacile.domain.repository.ProfessionRepository;
import be.profacile.soinfacile.domain.repository.AdministrateurRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class TypeSoinServiceImpl implements TypeSoinService {
    private final TypeSoinRepository typesSoins;
    private final ProfessionRepository professions;
    private final AdministrateurRepository administrateurs;

    public TypeSoinServiceImpl(TypeSoinRepository typesSoins, ProfessionRepository professions, AdministrateurRepository administrateurs) {
        this.typesSoins = typesSoins;
        this.professions = professions;
        this.administrateurs = administrateurs;
    }

    // UML : UC consulter les types de soins.
    @Override
    public List<TypeSoin> rechercher() {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Lire le catalogue des soins ; retourner liste vide si nécessaire.
        // TODO 3. Mapper durée, prescriptionRequise et professions compatibles sans données patient.
        throw new UnsupportedOperationException("TypeSoinService.rechercher à implémenter");
    }

    // UML : UC gérer les soins / association professions autorisées.
    @Override
    @Transactional
    public TypeSoin creer(CreationTypeSoinRequest request, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Vérifier administrateur et request non nulle.
        // TODO 3. Valider libelle non blanc (100), dureeMinutes > 0, prescriptionRequise renseigné et au moins une profession.
        // TODO 4. Charger toutes les professions et refuser les identifiants absents ; vérifier unicité du libellé.
        // TODO 5. Créer le soin et sa collection de professions ; sauvegarder sans supprimer le référentiel partagé.
        throw new UnsupportedOperationException("TypeSoinService.creer à implémenter");
    }
}
