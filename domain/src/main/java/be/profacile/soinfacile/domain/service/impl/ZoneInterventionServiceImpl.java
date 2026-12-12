package be.profacile.soinfacile.domain.service.impl;

import static be.profacile.soinfacile.domain.service.impl.ReglesMetier.*;

import be.profacile.soinfacile.domain.exception.AccesInterditException;
import be.profacile.soinfacile.domain.model.ZoneIntervention;
import be.profacile.soinfacile.domain.repository.PrestataireRepository;
import be.profacile.soinfacile.domain.repository.ZoneInterventionRepository;
import be.profacile.soinfacile.domain.service.ZoneInterventionService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class ZoneInterventionServiceImpl implements ZoneInterventionService {
    private final ZoneInterventionRepository zones;
    private final PrestataireRepository prestataires;

    public ZoneInterventionServiceImpl(
            ZoneInterventionRepository zones, PrestataireRepository prestataires) {
        this.zones = zones;
        this.prestataires = prestataires;
    }

    // UML : Association couvrir / périmètre du prestataire.
    @Override
    public List<ZoneIntervention> rechercherMesZones(String emailAuthentifie) {
        var a =
                prestataires
                        .findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Prestataire requis"));
        return zones.findByPrestataireId(a.getId());
    }

    // UML : UC gérer son périmètre / relation prestataire.
    @Override
    @Transactional
    public ZoneIntervention ajouterMaZone(String codePostal, String emailAuthentifie) {
        var a =
                prestataires
                        .findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Prestataire requis"));
        exiger(codePostal != null && codePostal.matches("[0-9]{4}"), "Code postal invalide");
        a = reference(prestataires.findForModification(a.getId()));
        etat(
                !zones.existsByPrestataireIdAndCodePostal(a.getId(), codePostal),
                "Zone déjà couverte");
        ZoneIntervention z = new ZoneIntervention();
        z.setCodePostal(codePostal);
        z.setPrestataire(a);
        a.getZonesIntervention().add(z);
        return zones.saveAndFlush(z);
    }
}
