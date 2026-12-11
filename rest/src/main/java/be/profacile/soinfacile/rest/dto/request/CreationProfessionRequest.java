package be.profacile.soinfacile.rest.dto.request;

import jakarta.validation.constraints.*;

/** Action : les scalaires validés sont passés au service, sans entité artificielle. */
public record CreationProfessionRequest(@NotBlank @Size(max = 50) String libelle) {}
