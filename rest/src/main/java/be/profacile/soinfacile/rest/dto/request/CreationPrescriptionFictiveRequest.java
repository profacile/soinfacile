package be.profacile.soinfacile.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationPrescriptionFictiveRequest(
        @NotBlank @Size(max = 255) String nomFichier,
        @NotBlank @Pattern(regexp = "fictif:[a-zA-Z0-9_-]{1,120}")
                String referenceStockageProtege
) {
    @Override
    public String toString() {
        return "Données confidentielles";
    }
}
