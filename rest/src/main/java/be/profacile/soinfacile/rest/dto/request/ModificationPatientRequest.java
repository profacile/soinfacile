package be.profacile.soinfacile.rest.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record ModificationPatientRequest(
        @Size(max = 80) @Pattern(regexp = "(?s).*\\S.*") String nom,
        @Size(max = 80) @Pattern(regexp = "(?s).*\\S.*") String prenom,
        @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*") String adresseSoins,
        @Pattern(regexp = "[0-9]{4}") @Pattern(regexp = "(?s).*\\S.*") String codePostal,
        @Size(max = 150) String personneContact,
        @Size(max = 20) String telephone
) {}
