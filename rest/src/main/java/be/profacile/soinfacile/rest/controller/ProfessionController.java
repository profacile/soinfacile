package be.profacile.soinfacile.rest.controller;

import be.profacile.soinfacile.domain.service.ProfessionService;
import be.profacile.soinfacile.rest.dto.request.CreationProfessionRequest;
import be.profacile.soinfacile.rest.dto.response.ProfessionResponse;
import be.profacile.soinfacile.rest.mapper.ProfessionMapper;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/professions")
public class ProfessionController {
    private final ProfessionService service;
    private final ProfessionMapper mapper;

    public ProfessionController(ProfessionService service, ProfessionMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<ProfessionResponse> rechercher() {
        return service.rechercher().stream().map(mapper::toResponse).toList();
    }

    @PostMapping
    public ResponseEntity<ProfessionResponse> creer(
            @Valid @RequestBody CreationProfessionRequest request, Principal principal) {
        var response = mapper.toResponse(service.creer(request.libelle(), principal.getName()));
        return ResponseEntity.created(URI.create("/api/professions/" + response.id()))
                .body(response);
    }
}
