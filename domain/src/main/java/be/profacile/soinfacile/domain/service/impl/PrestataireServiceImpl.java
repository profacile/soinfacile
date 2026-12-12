package be.profacile.soinfacile.domain.service.impl;

import static be.profacile.soinfacile.domain.service.impl.ReglesMetier.*;

import be.profacile.soinfacile.domain.exception.AccesInterditException;
import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.domain.model.Prestation;
import be.profacile.soinfacile.domain.model.Profession;
import be.profacile.soinfacile.domain.repository.PrestataireRepository;
import be.profacile.soinfacile.domain.repository.PrestationRepository;
import be.profacile.soinfacile.domain.repository.TypeSoinRepository;
import be.profacile.soinfacile.domain.repository.ZoneInterventionRepository;
import be.profacile.soinfacile.domain.service.PrestataireService;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class PrestataireServiceImpl implements PrestataireService {
    private final PrestataireRepository prestataires;
    private final TypeSoinRepository typesSoins;
    private final ZoneInterventionRepository zones;
    private final PrestationRepository prestations;

    public PrestataireServiceImpl(
            PrestataireRepository prestataires,
            TypeSoinRepository typesSoins,
            ZoneInterventionRepository zones,
            PrestationRepository prestations) {
        this.prestataires = prestataires;
        this.typesSoins = typesSoins;
        this.zones = zones;
        this.prestations = prestations;
    }

    // UML : UC rechercher un prestataire / soin et zone.
    @Override
    public List<Prestataire> rechercher(Long typeSoinId, String codePostal, int page, int taille) {
        exiger(codePostal != null && codePostal.matches("[0-9]{4}"), "Code postal invalide");
        exiger(page >= 0 && taille >= 1 && taille <= 100, "Pagination invalide");
        var soin = reference(typesSoins.findById(idValide(typeSoinId)));
        Set<Long> ids = new HashSet<>();
        for (Profession profession : soin.getProfessions()) ids.add(profession.getId());
        if (ids.isEmpty()) return List.of();
        return prestataires
                .rechercherEligibles(
                        ids,
                        codePostal,
                        PageRequest.of(page, taille, Sort.by("nom", "prenom", "id")))
                .getContent();
    }

    // UML : UC planning du prestataire / périmètre propriétaire.
    @Override
    public List<Prestation> consulterMonPlanning(
            LocalDate debut, LocalDate fin, String emailAuthentifie) {
        var a =
                prestataires
                        .findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Prestataire requis"));
        exiger(debut != null && fin != null && !fin.isBefore(debut), "Intervalle invalide");
        return prestations.findByPrestataireIdAndDateHeureBetweenOrderByDateHeureAsc(
                a.getId(), debut.atStartOfDay(), fin.atTime(LocalTime.MAX));
    }
}
