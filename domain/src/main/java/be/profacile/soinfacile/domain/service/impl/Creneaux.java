package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.model.Disponibilite;
import be.profacile.soinfacile.domain.model.JourSemaine;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** Règles de calcul sur les créneaux (PFD-89) : couverture par une plage et chevauchement. */
final class Creneaux {
    private Creneaux() {
    }

    static JourSemaine jourDe(LocalDateTime dateHeure) {
        return JourSemaine.values()[dateHeure.getDayOfWeek().getValue() - 1];
    }

    /** Vrai si [debut, debut + duree] tient entièrement dans une plage du même jour. */
    static boolean couvertParUnePlage(List<Disponibilite> plages, LocalDateTime debut, int dureeMinutes) {
        if (plages == null || debut == null || dureeMinutes <= 0) {
            return false;
        }
        LocalDateTime fin = debut.plusMinutes(dureeMinutes);
        if (!fin.toLocalDate().equals(debut.toLocalDate())) {
            return false; // un soin ne déborde pas sur le jour suivant
        }
        JourSemaine jour = jourDe(debut);
        LocalTime heureDebut = debut.toLocalTime();
        LocalTime heureFin = fin.toLocalTime();
        return plages.stream().anyMatch(p -> p.getJour() == jour
                && p.getHeureDebut() != null && p.getHeureFin() != null
                && !heureDebut.isBefore(p.getHeureDebut())
                && !heureFin.isAfter(p.getHeureFin()));
    }

    /** Intervalles semi-ouverts [a, a + da[ et [b, b + db[ : se toucher bout à bout n'est pas un chevauchement. */
    static boolean chevauchent(LocalDateTime a, int dureeA, LocalDateTime b, int dureeB) {
        if (a == null || b == null) {
            return false;
        }
        return a.isBefore(b.plusMinutes(dureeB)) && b.isBefore(a.plusMinutes(dureeA));
    }
}
