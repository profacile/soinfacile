package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.exception.AccesInterditException;
import be.profacile.soinfacile.domain.exception.RessourceIntrouvableException;
import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.domain.model.Prestation;
import be.profacile.soinfacile.domain.model.StatutCompte;
import be.profacile.soinfacile.domain.repository.PrestataireRepository;
import be.profacile.soinfacile.domain.repository.PrestationRepository;
import be.profacile.soinfacile.domain.repository.TypeSoinRepository;
import be.profacile.soinfacile.domain.repository.ZoneInterventionRepository;
import be.profacile.soinfacile.domain.service.PrestataireService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

/** Recherche des prestataires validés et planning du prestataire connecté. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class PrestataireServiceImpl implements PrestataireService {
    private static final int TAILLE_MAX = 100;

    private final PrestataireRepository prestataires;
    private final TypeSoinRepository typesSoins;
    private final ZoneInterventionRepository zones;
    private final PrestationRepository prestations;

    public PrestataireServiceImpl(PrestataireRepository prestataires, TypeSoinRepository typesSoins, ZoneInterventionRepository zones, PrestationRepository prestations) {
        this.prestataires = prestataires;
        this.typesSoins = typesSoins;
        this.zones = zones;
        this.prestations = prestations;
    }

    // Contrat : PrestataireServiceExerciceTest.codePostalInvalideRefuse / paginationNulleRefusee
    @Override
    public List<Prestataire> rechercher(Long typeSoinId, String codePostal, int page, int taille) {
        // 1. Validation de la saisie, avant toute lecture.
        if (typeSoinId == null) {
            throw new IllegalArgumentException("Le type de soin est obligatoire");
        }
        if (codePostal == null || !codePostal.matches("\\d{4}")) {
            throw new IllegalArgumentException("Le code postal doit contenir 4 chiffres");
        }
        if (page < 0) {
            throw new IllegalArgumentException("La page doit être positive ou nulle");
        }
        if (taille < 1 || taille > TAILLE_MAX) {
            throw new IllegalArgumentException("La taille de page doit être comprise entre 1 et " + TAILLE_MAX);
        }

        // 2. Le soin doit exister.
        if (!typesSoins.existsById(typeSoinId)) {
            throw new RessourceIntrouvableException("Type de soin introuvable");
        }

        // 3. Filtrage et pagination faits par la base (ordre stable pour la pagination).
        var pagination = PageRequest.of(page, taille, Sort.by("nom", "prenom", "id"));
        return prestataires
                .rechercherPourSoinEtZone(typeSoinId, codePostal, StatutCompte.VALIDE, pagination)
                .getContent();
    }

    // Contrat : PrestataireServiceExerciceTest.planningNonAuthentifieRefuse
    @Override
    public List<Prestation> consulterMonPlanning(LocalDate debut, LocalDate fin, String emailAuthentifie) {
        // 1. Le compte connecté doit être un prestataire.
        if (emailAuthentifie == null) {
            throw new AccesInterditException("Authentification requise");
        }
        Prestataire moi = prestataires.findByEmail(emailAuthentifie)
                .orElseThrow(() -> new AccesInterditException("Planning réservé au prestataire connecté"));

        // 2. Période valide.
        if (debut == null || fin == null || debut.isAfter(fin)) {
            throw new IllegalArgumentException("La période est invalide (début après fin)");
        }

        // 3. Uniquement SES prestations, dans la période, triées par date.
        return prestations.findByPrestataireIdAndDateHeureBetweenOrderByDateHeureAsc(
                moi.getId(), debut.atStartOfDay(), fin.atTime(LocalTime.MAX));
    }
}