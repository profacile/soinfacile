package be.profacile.soinfacile.rest.dto.request;


/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationPrescriptionFictiveRequest(String nomFichier, String referenceStockageProtege) {
}
