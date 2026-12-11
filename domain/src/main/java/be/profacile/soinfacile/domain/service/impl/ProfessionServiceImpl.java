package be.profacile.soinfacile.domain.service.impl;

import static be.profacile.soinfacile.domain.service.impl.ReglesMetier.*;

import be.profacile.soinfacile.domain.exception.*;
import be.profacile.soinfacile.domain.model.*;
import be.profacile.soinfacile.domain.model.Profession;
import be.profacile.soinfacile.domain.repository.AdministrateurRepository;
import be.profacile.soinfacile.domain.repository.ProfessionRepository;
import be.profacile.soinfacile.domain.service.ProfessionService;

import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.List;

/** Service transactionnel des cas d’utilisation UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class ProfessionServiceImpl implements ProfessionService {
    private final ProfessionRepository professions;
    private final AdministrateurRepository administrateurs;

    public ProfessionServiceImpl(
            ProfessionRepository professions, AdministrateurRepository administrateurs) {
        this.professions = professions;
        this.administrateurs = administrateurs;
    }

    // UML : UC consulter le référentiel professionnel.
    @Override
    public List<Profession> rechercher() {
        return professions.findAll();
    }

    // UML : UC administration du référentiel / unicité.
    @Override
    @Transactional
    public Profession creer(String libelle, String emailAuthentifie) {
        administrateurs
                .findByEmail(identite(emailAuthentifie))
                .orElseThrow(() -> new AccesInterditException("Administrateur requis"));
        String valeur = texte(libelle, 50);
        etat(professions.findByLibelleIgnoreCase(valeur).isEmpty(), "Profession déjà existante");
        Profession p = new Profession();
        p.setLibelle(valeur);
        return professions.saveAndFlush(p);
    }
}
