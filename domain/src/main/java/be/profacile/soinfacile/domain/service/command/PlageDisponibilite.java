package be.profacile.soinfacile.domain.service.command;

import be.profacile.soinfacile.domain.model.JourSemaine;
import java.time.LocalTime;

/** Données métier : le mapper REST construit cette commande après validation HTTP. */
public record PlageDisponibilite(JourSemaine jour, LocalTime heureDebut, LocalTime heureFin) {
}
