package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.model.Administrateur;
import be.profacile.soinfacile.domain.model.Disponibilite;
import be.profacile.soinfacile.domain.model.JourSemaine;
import be.profacile.soinfacile.domain.model.Patient;
import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.domain.model.Profession;
import be.profacile.soinfacile.domain.model.RoleUtilisateur;
import be.profacile.soinfacile.domain.model.StatutCompte;
import be.profacile.soinfacile.domain.model.TypeSoin;
import be.profacile.soinfacile.domain.model.Utilisateur;
import be.profacile.soinfacile.domain.model.ZoneIntervention;
import be.profacile.soinfacile.domain.repository.PrestataireRepository;
import be.profacile.soinfacile.domain.repository.ProfessionRepository;
import be.profacile.soinfacile.domain.repository.TypeSoinRepository;
import be.profacile.soinfacile.domain.repository.UtilisateurRepository;
import be.profacile.soinfacile.domain.service.InitialisationLocaleService;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Service
@Profile("local")
public class InitialisationLocaleServiceImpl implements InitialisationLocaleService {
    private final UtilisateurRepository utilisateurs;
    private final ProfessionRepository professions;
    private final TypeSoinRepository soins;
    private final PrestataireRepository prestataires;

    public InitialisationLocaleServiceImpl(
            UtilisateurRepository utilisateurs,
            ProfessionRepository professions,
            TypeSoinRepository soins,
            PrestataireRepository prestataires) {
        this.utilisateurs = utilisateurs;
        this.professions = professions;
        this.soins = soins;
        this.prestataires = prestataires;
    }

    @Override
    @Transactional
    public void initialiser(String hash) {
        if (hash == null || !hash.startsWith("$2"))
            throw new IllegalArgumentException("Hash BCrypt requis");
        if (utilisateurs.findByEmail("admin@example.invalid").isEmpty()) {
            Administrateur admin = new Administrateur();
            commun(admin, "admin@example.invalid", RoleUtilisateur.ADMINISTRATEUR, hash);
            utilisateurs.saveAndFlush(admin);
        }
        if (utilisateurs.findByEmail("patient@example.invalid").isEmpty()) {
            Patient patient = new Patient();
            commun(patient, "patient@example.invalid", RoleUtilisateur.PATIENT, hash);
            patient.setNom("Patient");
            patient.setPrenom("Fictif");
            patient.setAdresseSoins("Adresse strictement fictive");
            patient.setCodePostal("1000");
            utilisateurs.saveAndFlush(patient);
        }
        var profession =
                professions
                        .findByLibelleIgnoreCase("Profession fictive")
                        .orElseGet(
                                () -> {
                                    Profession p = new Profession();
                                    p.setLibelle("Profession fictive");
                                    return professions.saveAndFlush(p);
                                });
        if (soins.findByLibelleIgnoreCase("Soin fictif").isEmpty()) {
            TypeSoin soin = new TypeSoin();
            soin.setLibelle("Soin fictif");
            soin.setDureeMinutes(30);
            soin.setPrescriptionRequise(true);
            soin.setProfessions(new HashSet<>(Set.of(profession)));
            soins.saveAndFlush(soin);
        }
        if (utilisateurs.findByEmail("prestataire@example.invalid").isEmpty()) {
            Prestataire prestataire = new Prestataire();
            commun(prestataire, "prestataire@example.invalid", RoleUtilisateur.PRESTATAIRE, hash);
            prestataire.setNom("Prestataire");
            prestataire.setPrenom("Fictif");
            prestataire.setStatutCompte(StatutCompte.VALIDE);
            prestataire.setNumeroProfessionnel("FICTIF-LOCAL");
            prestataire.setProfession(profession);
            ZoneIntervention zone = new ZoneIntervention();
            zone.setCodePostal("1000");
            zone.setPrestataire(prestataire);
            prestataire.getZonesIntervention().add(zone);
            for (JourSemaine jour : JourSemaine.values()) {
                Disponibilite d = new Disponibilite();
                d.setPrestataire(prestataire);
                d.setJour(jour);
                d.setHeureDebut(LocalTime.MIN);
                d.setHeureFin(LocalTime.of(23, 59));
                prestataire.getDisponibilites().add(d);
            }
            prestataires.saveAndFlush(prestataire);
        }
    }

    private void commun(Utilisateur utilisateur, String email, RoleUtilisateur role, String hash) {
        utilisateur.setEmail(email);
        utilisateur.setRole(role);
        utilisateur.setMotDePasse(hash);
    }
}
