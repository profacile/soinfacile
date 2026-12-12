package be.profacile.soinfacile.domain.service.impl;

import static be.profacile.soinfacile.domain.service.impl.ReglesMetier.*;

import be.profacile.soinfacile.domain.model.Disponibilite;
import be.profacile.soinfacile.domain.model.Prescription;
import be.profacile.soinfacile.domain.model.Prestation;
import java.time.LocalDateTime;
import java.util.List;

final class ReglesPlanning {
    private ReglesPlanning() {}

    static void plagesValides(List<Disponibilite> plages) {
        exiger(plages != null, "Plages requises");
        for (Disponibilite p : plages)
            exiger(
                    p != null
                            && p.getJour() != null
                            && p.getHeureDebut() != null
                            && p.getHeureFin() != null
                            && p.getHeureDebut().isBefore(p.getHeureFin()),
                    "Plage invalide");
        for (int i = 0; i < plages.size(); i++)
            for (int j = i + 1; j < plages.size(); j++) {
                var a = plages.get(i);
                var b = plages.get(j);
                exiger(
                        a.getJour() != b.getJour()
                                || !a.getHeureDebut().isBefore(b.getHeureFin())
                                || !b.getHeureDebut().isBefore(a.getHeureFin()),
                        "Plages qui se chevauchent");
            }
    }

    static boolean couvre(List<Disponibilite> plages, Prestation p) {
        LocalDateTime debut = p.getDateHeure(), fin = debut.plusMinutes(p.getDureeMinutes());
        return debut.toLocalDate().equals(fin.toLocalDate())
                && plages.stream()
                        .anyMatch(
                                d ->
                                        d.getJour().ordinal() == debut.getDayOfWeek().getValue() - 1
                                                && !debut.toLocalTime().isBefore(d.getHeureDebut())
                                                && !fin.toLocalTime().isAfter(d.getHeureFin()));
    }

    static void prescriptionValide(Prescription p) {
        if (p == null) return;
        texte(p.getNomFichier(), 255);
        exiger(
                p.getCheminChiffre() != null
                        && p.getCheminChiffre().matches("fictif:[a-zA-Z0-9_-]{1,120}"),
                "Référence fictive attendue : fictif:identifiant (aucun fichier réel)");
    }
}
