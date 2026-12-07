package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.exception.AccesInterditException;
import be.profacile.soinfacile.domain.exception.ConflitMetierException;
import be.profacile.soinfacile.domain.exception.RessourceIntrouvableException;
import be.profacile.soinfacile.domain.model.Profession;
import be.profacile.soinfacile.domain.model.TypeSoin;
import be.profacile.soinfacile.domain.repository.AdministrateurRepository;
import be.profacile.soinfacile.domain.repository.ProfessionRepository;
import be.profacile.soinfacile.domain.repository.TypeSoinRepository;
import be.profacile.soinfacile.domain.service.TypeSoinService;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.transaction.annotation.Transactional;

/** Catalogue des soins : lecture publique, création réservée à l'administrateur. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class TypeSoinServiceImpl implements TypeSoinService {
    private static final int LIBELLE_MAX = 100;

    private final TypeSoinRepository typesSoins;
    private final ProfessionRepository professions;
    private final AdministrateurRepository administrateurs;

    public TypeSoinServiceImpl(TypeSoinRepository typesSoins, ProfessionRepository professions, AdministrateurRepository administrateurs) {
        this.typesSoins = typesSoins;
        this.professions = professions;
        this.administrateurs = administrateurs;
    }

    // Contrat : TypeSoinServiceExerciceTest.cataloguePublicDesSoins
    @Override
    public List<TypeSoin> rechercher() {
        return typesSoins.findAll();
    }

    // Contrat : TypeSoinServiceExerciceTest.soinSansProfessionRefuse / creationLieLaProfessionChargeeEnBase
    @Override
    @Transactional
    public TypeSoin creer(TypeSoin donnees, Set<Long> professionIds, String emailAuthentifie) {
        // 1. Droits d'abord.
        if (emailAuthentifie == null || administrateurs.findByEmail(emailAuthentifie).isEmpty()) {
            throw new AccesInterditException("Création de soin réservée à l'administrateur");
        }

        // 2. Validation de la saisie (donnees vient du mapper REST).
        if (donnees == null) {
            throw new IllegalArgumentException("Les données du soin sont obligatoires");
        }
        String libelle = donnees.getLibelle();
        if (libelle == null || libelle.isBlank()) {
            throw new IllegalArgumentException("Le libellé est obligatoire");
        }
        libelle = libelle.trim();
        if (libelle.length() > LIBELLE_MAX) {
            throw new IllegalArgumentException("Le libellé dépasse " + LIBELLE_MAX + " caractères");
        }
        if (donnees.getDureeMinutes() <= 0) {
            throw new IllegalArgumentException("La durée doit être positive");
        }
        if (professionIds == null || professionIds.isEmpty()) {
            throw new IllegalArgumentException("Au moins une profession autorisée est obligatoire");
        }

        // 3. Charger les vraies professions en base ; refuser un identifiant inconnu.
        List<Profession> trouvees = professions.findAllById(professionIds);
        if (trouvees.size() != professionIds.size()) {
            throw new RessourceIntrouvableException("Profession introuvable");
        }

        // 4. Unicité du libellé.
        if (typesSoins.findByLibelleIgnoreCase(libelle).isPresent()) {
            throw new ConflitMetierException("Ce type de soin existe déjà");
        }

        // 5. Nouveau soin : on recopie seulement les champs autorisés, jamais l'objet reçu.
        TypeSoin soin = new TypeSoin();
        soin.setLibelle(libelle);
        soin.setDureeMinutes(donnees.getDureeMinutes());
        soin.setPrescriptionRequise(donnees.getPrescriptionRequise());
        soin.setProfessions(new HashSet<>(trouvees));
        return typesSoins.save(soin);
    }
}