package be.profacile.soinfacile.rest.dto.request;

import jakarta.validation.constraints.NotBlank;

/** Action : les scalaires validés sont passés au service, sans entité artificielle. */
public record CloturePrestationRequest(
        @NotBlank String notePassage
) {
    @Override
    public String toString() {
        return "Données confidentielles";
    }
}
