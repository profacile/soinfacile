package be.profacile.soinfacile.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationTypeSoinRequest(
        @NotBlank @Size(max = 100) String libelle,
        @NotNull Boolean prescriptionRequise,
        @NotNull @Positive Integer dureeMinutes,
        @NotEmpty Set<@NotNull @Positive Long> professionIds
) {}
