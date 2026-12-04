package be.profacile.soinfacile.domain.dto.request;

import be.profacile.soinfacile.domain.model.JourSemaine;
import java.time.LocalTime;

/** DTO d’entrée partagé par le contrôleur REST et le service. */
public record PlageDisponibiliteRequest(JourSemaine jour, LocalTime heureDebut, LocalTime heureFin) {
}
