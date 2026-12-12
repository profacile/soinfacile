package be.profacile.soinfacile.domain.service;

import be.profacile.soinfacile.domain.security.JetonConnexion;

public interface AuthentificationService {
    JetonConnexion connecter(String email, String motDePasse);
}
