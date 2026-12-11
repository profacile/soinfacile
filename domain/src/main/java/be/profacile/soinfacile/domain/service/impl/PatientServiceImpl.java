package be.profacile.soinfacile.domain.service.impl;

import static be.profacile.soinfacile.domain.service.impl.ReglesMetier.*;

import be.profacile.soinfacile.domain.exception.*;
import be.profacile.soinfacile.domain.model.*;
import be.profacile.soinfacile.domain.model.Patient;
import be.profacile.soinfacile.domain.repository.PatientRepository;
import be.profacile.soinfacile.domain.service.PatientService;

import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;

/** Service transactionnel des cas d’utilisation UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class PatientServiceImpl implements PatientService {
    private final PatientRepository patients;

    public PatientServiceImpl(PatientRepository patients) {
        this.patients = patients;
    }

    // UML : UC profil patient / accès aux seules données personnelles.
    @Override
    public Patient consulterMonProfil(String emailAuthentifie) {
        return patients.findByEmail(identite(emailAuthentifie))
                .orElseThrow(() -> new AccesInterditException("Patient requis"));
    }

    // UML : Activité mise à jour des coordonnées / PATCH.
    @Override
    @Transactional
    public Patient modifierMonProfil(Patient donnees, String emailAuthentifie) {
        Patient acteur = consulterMonProfil(emailAuthentifie);
        exiger(donnees != null, "Profil requis");
        if (donnees.getNom() != null) texte(donnees.getNom(), 80);
        if (donnees.getPrenom() != null) texte(donnees.getPrenom(), 80);
        if (donnees.getAdresseSoins() != null) texte(donnees.getAdresseSoins(), 255);
        if (donnees.getCodePostal() != null)
            exiger(donnees.getCodePostal().matches("[0-9]{4}"), "Code postal invalide");
        facultatif(donnees.getPersonneContact(), 150);
        facultatif(donnees.getTelephone(), 20);
        Patient cible = reference(patients.findForModification(acteur.getId()));
        if (donnees.getNom() != null) cible.setNom(donnees.getNom().strip());
        if (donnees.getPrenom() != null) cible.setPrenom(donnees.getPrenom().strip());
        if (donnees.getAdresseSoins() != null)
            cible.setAdresseSoins(donnees.getAdresseSoins().strip());
        if (donnees.getCodePostal() != null) cible.setCodePostal(donnees.getCodePostal());
        if (donnees.getPersonneContact() != null)
            cible.setPersonneContact(donnees.getPersonneContact().strip());
        if (donnees.getTelephone() != null) cible.setTelephone(donnees.getTelephone().strip());
        return patients.saveAndFlush(cible);
    }
}
