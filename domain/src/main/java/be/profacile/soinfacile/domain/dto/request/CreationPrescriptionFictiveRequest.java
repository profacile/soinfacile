package be.profacile.soinfacile.domain.dto.request;


/** DTO d’entrée partagé par le contrôleur REST et le service. */
public record CreationPrescriptionFictiveRequest(String nomFichier, String referenceStockageProtege) {
}
