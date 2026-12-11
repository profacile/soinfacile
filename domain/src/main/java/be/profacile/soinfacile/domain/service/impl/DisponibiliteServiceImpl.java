package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.exception.AccesInterditException;
import be.profacile.soinfacile.domain.exception.ConflitMetierException;
import be.profacile.soinfacile.domain.model.Disponibilite;
import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.domain.model.Prestation;
import be.profacile.soinfacile.domain.model.StatutPrestation;
import be.profacile.soinfacile.domain.repository.DisponibiliteRepository;
import be.profacile.soinfacile.domain.repository.PrestataireRepository;
import be.profacile.soinfacile.domain.repository.PrestationRepository;
import be.profacile.soinfacile.domain.service.DisponibiliteService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

/** PFD-89 : remplacement des plages de disponibilité du prestataire connecté. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class DisponibiliteServiceImpl implements DisponibiliteService {
    private final DisponibiliteRepository disponibilites;
    private final PrestataireRepository prestataires;
    private final PrestationRepository prestations;

    public DisponibiliteServiceImpl(DisponibiliteRepository disponibilites, PrestataireRepository prestataires, PrestationRepository prestations) {
        this.disponibilites = disponibilites;
        this.prestataires = prestataires;
        this.prestations = prestations;
    }

    // Contrat : DisponibiliteServiceExerciceTest.plageInverseeRefuseeSansSuppression
    @Override
    @Transactional
    public List<Disponibilite> remplacerMesPlages(List<Disponibilite> plages, String emailAuthentifie) {
        // 1. Prestataire connecté uniquement.
        if (emailAuthentifie == null) {
            throw new AccesInterditException("Authentification requise");
        }
        Prestataire moi = prestataires.findByEmail(emailAuthentifie)
                .orElseThrow(() -> new AccesInterditException("Disponibilités réservées au prestataire connecté"));

        // 2. Validation complète AVANT toute modification : une erreur laisse l'ancien planning intact.
        if (plages == null) {
            throw new IllegalArgumentException("La liste des plages est obligatoire (vide pour tout retirer)");
        }
        for (Disponibilite plage : plages) {
            if (plage == null || plage.getJour() == null
                    || plage.getHeureDebut() == null || plage.getHeureFin() == null) {
                throw new IllegalArgumentException("Chaque plage doit avoir un jour, une heure de début et une heure de fin");
            }
            if (!plage.getHeureDebut().isBefore(plage.getHeureFin())) {
                throw new IllegalArgumentException("L'heure de début doit précéder l'heure de fin");
            }
        }
        List<Disponibilite> triees = new ArrayList<>(plages);
        triees.sort(Comparator.comparing(Disponibilite::getJour).thenComparing(Disponibilite::getHeureDebut));
        for (int i = 1; i < triees.size(); i++) {
            Disponibilite precedente = triees.get(i - 1);
            Disponibilite courante = triees.get(i);
            if (precedente.getJour() == courante.getJour()
                    && courante.getHeureDebut().isBefore(precedente.getHeureFin())) {
                throw new IllegalArgumentException("Deux plages du même jour se chevauchent");
            }
        }

        // 3. Les rendez-vous déjà acceptés doivent rester couverts : on refuse plutôt que d'annuler en silence.
        LocalDateTime maintenant = LocalDateTime.now();
        for (Prestation rdv : prestations.findByPrestataireIdOrderByDateHeureAsc(moi.getId())) {
            if (rdv.getStatut() == StatutPrestation.ACCEPTEE
                    && rdv.getDateHeure() != null && rdv.getDateHeure().isAfter(maintenant)
                    && !Creneaux.couvertParUnePlage(plages, rdv.getDateHeure(), rdv.getDureeMinutes())) {
                throw new ConflitMetierException("Ces plages ne couvrent plus un rendez-vous déjà accepté");
            }
        }

        // 4. Remplacement de SES plages uniquement (orphanRemoval supprime les anciennes) ; seuls les champs autorisés sont copiés.
        moi.getDisponibilites().clear();
        for (Disponibilite saisie : plages) {
            Disponibilite plage = new Disponibilite();
            plage.setJour(saisie.getJour());
            plage.setHeureDebut(saisie.getHeureDebut());
            plage.setHeureFin(saisie.getHeureFin());
            plage.setPrestataire(moi);
            moi.getDisponibilites().add(plage);
        }
        prestataires.save(moi);
        return List.copyOf(moi.getDisponibilites());
    }
}
