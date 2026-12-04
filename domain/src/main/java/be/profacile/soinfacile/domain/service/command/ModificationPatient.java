package be.profacile.soinfacile.domain.service.command;


/** Données métier : le mapper REST construit cette commande après validation HTTP. */
public record ModificationPatient(String nom, String prenom, String adresseSoins, String codePostal, String personneContact, String telephone) {
}
