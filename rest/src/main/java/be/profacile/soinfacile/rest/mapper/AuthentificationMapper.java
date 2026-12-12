package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.security.JetonConnexion;
import be.profacile.soinfacile.rest.dto.response.ConnexionResponse;

import org.springframework.stereotype.Component;

@Component
public class AuthentificationMapper {
    public ConnexionResponse toResponse(JetonConnexion jeton) {
        return new ConnexionResponse(jeton.valeur(), "Bearer", jeton.dureeSecondes());
    }
}
