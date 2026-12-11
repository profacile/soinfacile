package be.profacile.soinfacile.rest.dto.request;

import jakarta.validation.constraints.*;

/** Action : les scalaires validés sont passés au service, sans entité artificielle. */
public record AjoutZoneRequest(@NotBlank @Pattern(regexp = "[0-9]{4}") String codePostal) {}
