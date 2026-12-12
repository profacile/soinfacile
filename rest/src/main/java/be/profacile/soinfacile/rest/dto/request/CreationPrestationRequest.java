package be.profacile.soinfacile.rest.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationPrestationRequest(
        @NotNull @Positive Long prestataireId,
        @NotNull @Positive Long typeSoinId,
        @NotNull LocalDateTime dateHeure,
        String remarques,
        @Valid CreationPrescriptionFictiveRequest prescription
) {}
