package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.exception.AuthentificationException;
import be.profacile.soinfacile.domain.repository.UtilisateurRepository;
import be.profacile.soinfacile.domain.security.EmissionJeton;
import be.profacile.soinfacile.domain.security.JetonConnexion;
import be.profacile.soinfacile.domain.security.VerificationMotDePasse;
import be.profacile.soinfacile.domain.service.AuthentificationService;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Profile("local")
@Transactional(readOnly = true)
public class AuthentificationServiceImpl implements AuthentificationService {
    private final UtilisateurRepository utilisateurs;
    private final VerificationMotDePasse verification;
    private final EmissionJeton emission;

    public AuthentificationServiceImpl(
            UtilisateurRepository utilisateurs,
            VerificationMotDePasse verification,
            EmissionJeton emission) {
        this.utilisateurs = utilisateurs;
        this.verification = verification;
        this.emission = emission;
    }

    @Override
    public JetonConnexion connecter(String email, String motDePasse) {
        if (email == null || motDePasse == null || email.isBlank() || motDePasse.isBlank())
            throw new AuthentificationException();
        var utilisateur = utilisateurs.findByEmail(email.strip()).orElse(null);
        boolean correct =
                verification.verifier(motDePasse, utilisateur == null ? null : utilisateur.getMotDePasse());
        if (utilisateur == null || !correct) throw new AuthentificationException();
        return emission.emettre(utilisateur.getEmail());
    }
}
