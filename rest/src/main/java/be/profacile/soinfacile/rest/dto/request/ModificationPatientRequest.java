package be.profacile.soinfacile.rest.dto.request;


/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record ModificationPatientRequest(String nom, String prenom, String adresseSoins, String codePostal, String personneContact, String telephone) {
}
