package be.profacile.soinfacile.domain.service.impl;

import static be.profacile.soinfacile.domain.service.impl.ReglesMetier.*;

import be.profacile.soinfacile.domain.exception.AccesInterditException;
import be.profacile.soinfacile.domain.model.Disponibilite;
import be.profacile.soinfacile.domain.model.Prestation;
import be.profacile.soinfacile.domain.model.StatutPrestation;
import be.profacile.soinfacile.domain.repository.DisponibiliteRepository;
import be.profacile.soinfacile.domain.repository.PrestataireRepository;
import be.profacile.soinfacile.domain.repository.PrestationRepository;
import be.profacile.soinfacile.domain.service.DisponibiliteService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class DisponibiliteServiceImpl implements DisponibiliteService {
    private final Clock horloge;
    private final DisponibiliteRepository disponibilites;
    private final PrestataireRepository prestataires;
    private final PrestationRepository prestations;

    public DisponibiliteServiceImpl(
            DisponibiliteRepository disponibilites,
            PrestataireRepository prestataires,
            PrestationRepository prestations,
            Clock horloge) {
        this.disponibilites = disponibilites;
        this.prestataires = prestataires;
        this.prestations = prestations;
        this.horloge = horloge;
    }

    // UML : UC disponibilités / activité de validation des créneaux.
    @Override
    @Transactional
    public List<Disponibilite> remplacerMesPlages(
            List<Disponibilite> plages, String emailAuthentifie) {
        var a =
                prestataires
                        .findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Prestataire requis"));
        ReglesPlanning.plagesValides(plages);
        a = reference(prestataires.findForModification(a.getId()));
        for (Prestation p :
                prestations.findByPrestataireIdAndStatutAndDateHeureGreaterThanEqual(
                        a.getId(), StatutPrestation.ACCEPTEE, LocalDateTime.now(horloge)))
            etat(ReglesPlanning.couvre(plages, p), "Une visite acceptée perdrait sa plage");
        List<Disponibilite> nouvelles = new ArrayList<>();
        for (Disponibilite saisie : plages) {
            Disponibilite d = new Disponibilite();
            d.setPrestataire(a);
            d.setJour(saisie.getJour());
            d.setHeureDebut(saisie.getHeureDebut());
            d.setHeureFin(saisie.getHeureFin());
            nouvelles.add(d);
        }
        a.getDisponibilites().clear();
        a.getDisponibilites().addAll(nouvelles);
        prestataires.saveAndFlush(a);
        return disponibilites.findByPrestataireId(a.getId());
    }
}
