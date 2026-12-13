package be.profacile.soinfacile.rest.controller;

import be.profacile.soinfacile.domain.service.PatientService;
import be.profacile.soinfacile.rest.dto.request.ModificationPatientRequest;
import be.profacile.soinfacile.rest.dto.response.PatientResponse;
import be.profacile.soinfacile.rest.mapper.PatientMapper;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/mon-profil")
public class PatientController {
    private final PatientService service;
    private final PatientMapper mapper;

    public PatientController(PatientService service, PatientMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public PatientResponse consulter(Principal principal) {
        return mapper.toResponse(service.consulterMonProfil(principal.getName()));
    }

    @PatchMapping
    public PatientResponse modifier(
            @Valid @RequestBody ModificationPatientRequest request, Principal principal) {
        return mapper.toResponse(
                service.modifierMonProfil(mapper.toEntity(request), principal.getName()));
    }
}
