package be.profacile.soinfacile.rest.controller;

import be.profacile.soinfacile.domain.service.TypeSoinService;
import be.profacile.soinfacile.rest.dto.request.CreationTypeSoinRequest;
import be.profacile.soinfacile.rest.dto.response.TypeSoinResponse;
import be.profacile.soinfacile.rest.mapper.TypeSoinMapper;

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
@RequestMapping("/api/types-soins")
public class TypeSoinController {
    private final TypeSoinService service;
    private final TypeSoinMapper mapper;

    public TypeSoinController(TypeSoinService service, TypeSoinMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<TypeSoinResponse> rechercher() {
        return service.rechercher().stream().map(mapper::toResponse).toList();
    }

    @PostMapping
    public ResponseEntity<TypeSoinResponse> creer(
            @Valid @RequestBody CreationTypeSoinRequest request, Principal principal) {
        var response =
                mapper.toResponse(
                        service.creer(
                                mapper.toEntity(request),
                                request.professionIds(),
                                principal.getName()));
        return ResponseEntity.created(URI.create("/api/types-soins/" + response.id()))
                .body(response);
    }
}
