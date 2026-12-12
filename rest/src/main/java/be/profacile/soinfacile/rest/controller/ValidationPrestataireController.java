package be.profacile.soinfacile.rest.controller;

import be.profacile.soinfacile.domain.service.AdministrateurService;
import be.profacile.soinfacile.rest.dto.response.PrestataireResponse;
import be.profacile.soinfacile.rest.mapper.PrestataireMapper;

import jakarta.validation.constraints.Positive;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/prestataires")
public class ValidationPrestataireController {
    private final AdministrateurService service;
    private final PrestataireMapper mapper;

    public ValidationPrestataireController(
            AdministrateurService service, PrestataireMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping("/{id}/validation")
    public PrestataireResponse valider(@PathVariable @Positive Long id, Principal principal) {
        return mapper.toResponse(service.validerPrestataire(id, principal.getName()));
    }
}
