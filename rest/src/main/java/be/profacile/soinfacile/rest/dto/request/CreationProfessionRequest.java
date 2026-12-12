package be.profacile.soinfacile.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Action : les scalaires validés sont passés au service, sans entité artificielle. */
public record CreationProfessionRequest(
        @NotBlank @Size(max = 50) String libelle
) {}
