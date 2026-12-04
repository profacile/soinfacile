package be.profacile.soinfacile.domain.dto.request;


/** DTO d’entrée partagé par le contrôleur REST et le service. */
public record ModificationPatientRequest(String nom, String prenom, String adresseSoins, String codePostal, String personneContact, String telephone) {
}
