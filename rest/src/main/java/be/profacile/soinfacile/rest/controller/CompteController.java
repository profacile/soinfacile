package be.profacile.soinfacile.rest.controller;

import be.profacile.soinfacile.domain.service.UtilisateurService;
import be.profacile.soinfacile.rest.dto.response.UtilisateurResponse;
import be.profacile.soinfacile.rest.mapper.UtilisateurMapper;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/mon-compte")
public class CompteController {
    private final UtilisateurService service;
    private final UtilisateurMapper mapper;

    public CompteController(UtilisateurService service, UtilisateurMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public UtilisateurResponse consulter(Principal principal) {
        return mapper.toResponse(service.consulterCompteConnecte(principal.getName()));
    }
}
