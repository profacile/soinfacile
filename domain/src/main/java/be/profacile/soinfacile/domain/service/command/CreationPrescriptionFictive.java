package be.profacile.soinfacile.domain.service.command;


/** Données métier : le mapper REST construit cette commande après validation HTTP. */
public record CreationPrescriptionFictive(String nomFichier, String referenceStockageProtege) {
}
