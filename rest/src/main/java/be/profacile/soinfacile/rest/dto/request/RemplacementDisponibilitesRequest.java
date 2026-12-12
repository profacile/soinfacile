package be.profacile.soinfacile.rest.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Une liste vide retire les plages, une liste absente est invalide. */
public record RemplacementDisponibilitesRequest(
        @NotNull @Size(max = 100) List<@NotNull @Valid PlageDisponibiliteRequest> plages
) {}
