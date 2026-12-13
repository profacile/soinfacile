package be.profacile.soinfacile.rest.controller;

import be.profacile.soinfacile.domain.service.PrescriptionService;
import be.profacile.soinfacile.rest.dto.response.PrescriptionResponse;
import be.profacile.soinfacile.rest.mapper.PrescriptionMapper;

import jakarta.validation.constraints.Positive;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/prestations")
public class PrescriptionController {
    private final PrescriptionService service;
    private final PrescriptionMapper mapper;

    public PrescriptionController(PrescriptionService service, PrescriptionMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping("/{id}/prescription")
    public ResponseEntity<PrescriptionResponse> consulter(
            @PathVariable @Positive Long id, Principal principal) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(mapper.toResponse(service.consulterMetadonnees(id, principal.getName())));
    }
}
