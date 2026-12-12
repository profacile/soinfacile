package be.profacile.soinfacile.rest.controller;

import be.profacile.soinfacile.domain.service.PrestataireService;
import be.profacile.soinfacile.rest.dto.response.PrestataireResponse;
import be.profacile.soinfacile.rest.mapper.PrestataireMapper;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/prestataires")
public class PrestataireController {
    private final PrestataireService service;
    private final PrestataireMapper mapper;

    public PrestataireController(PrestataireService service, PrestataireMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<PrestataireResponse> rechercher(
            @RequestParam Long typeSoinId,
            @RequestParam String codePostal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int taille) {
        return service.rechercher(typeSoinId, codePostal, page, taille).stream()
                .map(mapper::toResponse)
                .toList();
    }
}
