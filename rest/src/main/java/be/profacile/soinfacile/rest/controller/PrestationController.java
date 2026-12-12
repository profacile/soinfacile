package be.profacile.soinfacile.rest.controller;

import be.profacile.soinfacile.domain.service.PrestationService;
import be.profacile.soinfacile.rest.dto.request.CloturePrestationRequest;
import be.profacile.soinfacile.rest.dto.request.CreationPrestationRequest;
import be.profacile.soinfacile.rest.dto.response.CloturePrestationResponse;
import be.profacile.soinfacile.rest.dto.response.PrestationResponse;
import be.profacile.soinfacile.rest.mapper.PrescriptionMapper;
import be.profacile.soinfacile.rest.mapper.PrestationMapper;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PrestationController {
    private final PrestationService service;
    private final PrestationMapper mapper;
    private final PrescriptionMapper prescriptionMapper;

    public PrestationController(
            PrestationService service,
            PrestationMapper mapper,
            PrescriptionMapper prescriptionMapper) {
        this.service = service;
        this.mapper = mapper;
        this.prescriptionMapper = prescriptionMapper;
    }

    @GetMapping("/mes-prestations")
    public List<PrestationResponse> rechercher(Principal principal) {
        return service.rechercherAccessibles(principal.getName()).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @PostMapping("/prestations/{id}/acceptation")
    public PrestationResponse accepter(@PathVariable @Positive Long id, Principal principal) {
        return mapper.toResponse(service.accepter(id, principal.getName()));
    }

    @PostMapping("/prestations/{id}/refus")
    public PrestationResponse refuser(@PathVariable @Positive Long id, Principal principal) {
        return mapper.toResponse(service.refuser(id, principal.getName()));
    }

    @PostMapping("/prestations")
    public ResponseEntity<PrestationResponse> demander(
            @Valid @RequestBody CreationPrestationRequest request, Principal principal) {
        var prescription =
                request.prescription() == null
                        ? null
                        : prescriptionMapper.toEntity(request.prescription());
        var response =
                mapper.toResponse(
                        service.demander(
                                mapper.toEntity(request),
                                request.prestataireId(),
                                request.typeSoinId(),
                                prescription,
                                principal.getName()));
        return ResponseEntity.created(URI.create("/api/mes-prestations")).body(response);
    }

    @PostMapping("/prestations/{id}/annulation")
    public PrestationResponse annuler(@PathVariable @Positive Long id, Principal principal) {
        return mapper.toResponse(service.annuler(id, principal.getName()));
    }

    @PostMapping("/prestations/{id}/cloture")
    public ResponseEntity<CloturePrestationResponse> cloturer(
            @PathVariable @Positive Long id,
            @Valid @RequestBody CloturePrestationRequest request,
            Principal principal) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(
                        mapper.toClotureResponse(
                                service.cloturer(id, request.notePassage(), principal.getName())));
    }
}
