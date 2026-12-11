package be.profacile.soinfacile.domain.service.impl;

import static be.profacile.soinfacile.domain.service.impl.ReglesMetier.*;

import be.profacile.soinfacile.domain.exception.*;
import be.profacile.soinfacile.domain.model.*;
import be.profacile.soinfacile.domain.model.TypeSoin;
import be.profacile.soinfacile.domain.repository.AdministrateurRepository;
import be.profacile.soinfacile.domain.repository.ProfessionRepository;
import be.profacile.soinfacile.domain.repository.TypeSoinRepository;
import be.profacile.soinfacile.domain.service.TypeSoinService;

import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.List;
import java.util.Set;

/** Service transactionnel des cas d’utilisation UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class TypeSoinServiceImpl implements TypeSoinService {
    private final TypeSoinRepository typesSoins;
    private final ProfessionRepository professions;
    private final AdministrateurRepository administrateurs;

    public TypeSoinServiceImpl(
            TypeSoinRepository typesSoins,
            ProfessionRepository professions,
            AdministrateurRepository administrateurs) {
        this.typesSoins = typesSoins;
        this.professions = professions;
        this.administrateurs = administrateurs;
    }

    // UML : UC consulter les types de soins.
    @Override
    public List<TypeSoin> rechercher() {
        return typesSoins.findAll();
    }

    // UML : UC gérer les soins / association professions autorisées.
    @Override
    @Transactional
    public TypeSoin creer(TypeSoin donnees, Set<Long> professionIds, String emailAuthentifie) {
        administrateurs
                .findByEmail(identite(emailAuthentifie))
                .orElseThrow(() -> new AccesInterditException("Administrateur requis"));
        exiger(donnees != null, "Soin requis");
        String libelle = texte(donnees.getLibelle(), 100);
        exiger(donnees.getDureeMinutes() > 0, "Durée positive requise");
        exiger(
                professionIds != null && !professionIds.isEmpty(),
                "Au moins une profession requise");
        Set<Profession> chargees = new HashSet<>();
        for (Long id : professionIds) chargees.add(reference(professions.findById(idValide(id))));
        etat(typesSoins.findByLibelleIgnoreCase(libelle).isEmpty(), "Soin déjà existant");
        TypeSoin soin = new TypeSoin();
        soin.setLibelle(libelle);
        soin.setDureeMinutes(donnees.getDureeMinutes());
        soin.setPrescriptionRequise(donnees.getPrescriptionRequise());
        soin.setProfessions(chargees);
        return typesSoins.saveAndFlush(soin);
    }
}
