package be.profacile.soinfacile.rest.controller;

import be.profacile.soinfacile.domain.service.PrestataireService;
import be.profacile.soinfacile.rest.dto.response.PrestationResponse;
import be.profacile.soinfacile.rest.mapper.PrestationMapper;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/mon-planning")
public class PlanningController {
    private final PrestataireService service;
    private final PrestationMapper mapper;

    public PlanningController(PrestataireService service, PrestationMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<PrestationResponse> consulter(
            @RequestParam LocalDate debut, @RequestParam LocalDate fin, Principal principal) {
        return service.consulterMonPlanning(debut, fin, principal.getName()).stream()
                .map(mapper::toResponse)
                .toList();
    }
}
