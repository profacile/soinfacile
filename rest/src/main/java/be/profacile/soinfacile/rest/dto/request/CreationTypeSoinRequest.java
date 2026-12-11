package be.profacile.soinfacile.rest.dto.request;

import jakarta.validation.constraints.*;

import java.util.Set;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationTypeSoinRequest(
        @NotBlank @Size(max = 100) String libelle,
        @NotNull Boolean prescriptionRequise,
        @NotNull @Positive Integer dureeMinutes,
        Set<Long> professionIds) {}
