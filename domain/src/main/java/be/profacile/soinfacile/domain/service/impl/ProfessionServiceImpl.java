package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.exception.AccesInterditException;
import be.profacile.soinfacile.domain.exception.ConflitMetierException;
import be.profacile.soinfacile.domain.model.Profession;
import be.profacile.soinfacile.domain.repository.AdministrateurRepository;
import be.profacile.soinfacile.domain.repository.ProfessionRepository;
import be.profacile.soinfacile.domain.service.ProfessionService;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

/** Référentiel des professions : lecture publique, création réservée à l'administrateur. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class ProfessionServiceImpl implements ProfessionService {
    private static final int LIBELLE_MAX = 50;

    private final ProfessionRepository professions;
    private final AdministrateurRepository administrateurs;

    public ProfessionServiceImpl(ProfessionRepository professions, AdministrateurRepository administrateurs) {
        this.professions = professions;
        this.administrateurs = administrateurs;
    }

    // Contrat : ProfessionServiceExerciceTest.lecturePubliqueDuReferentiel
    @Override
    public List<Profession> rechercher() {
        return professions.findAll();
    }

    // Contrat : ProfessionServiceExerciceTest.creationReserveeAdmin
    @Override
    @Transactional
    public Profession creer(String libelle, String emailAuthentifie) {
        // 1. Droits d'abord : rien n'est lu ni écrit pour un non-administrateur.
        if (emailAuthentifie == null || administrateurs.findByEmail(emailAuthentifie).isEmpty()) {
            throw new AccesInterditException("Création de profession réservée à l'administrateur");
        }

        // 2. Validation de la saisie.
        if (libelle == null || libelle.isBlank()) {
            throw new IllegalArgumentException("Le libellé est obligatoire");
        }
        String valeur = libelle.trim();
        if (valeur.length() > LIBELLE_MAX) {
            throw new IllegalArgumentException("Le libellé dépasse " + LIBELLE_MAX + " caractères");
        }

        // 3. Unicité (la contrainte unique SQL protège aussi contre les écritures concurrentes).
        if (professions.findByLibelleIgnoreCase(valeur).isPresent()) {
            throw new ConflitMetierException("Cette profession existe déjà");
        }

        // 4. Création.
        Profession profession = new Profession();
        profession.setLibelle(valeur);
        return professions.save(profession);
    }
}