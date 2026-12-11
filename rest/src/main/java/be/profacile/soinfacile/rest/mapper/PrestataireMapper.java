package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.rest.dto.response.PrestataireResponse;
import org.springframework.stereotype.Component;

@Component
public class PrestataireMapper {
    public PrestataireResponse toResponse(Prestataire entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new PrestataireResponse(
                entity.getId(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getProfession() == null ? null : entity.getProfession().getId());
    }
}
