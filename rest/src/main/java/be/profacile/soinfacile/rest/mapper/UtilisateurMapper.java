package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.Utilisateur;
import be.profacile.soinfacile.rest.dto.response.UtilisateurResponse;
import org.springframework.stereotype.Component;

@Component
public class UtilisateurMapper {
    public UtilisateurResponse toResponse(Utilisateur entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new UtilisateurResponse(
                entity.getId(), entity.getEmail(), entity.getTelephone(), entity.getRole());
    }
}
