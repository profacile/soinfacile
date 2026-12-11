package be.profacile.soinfacile.domain.service.impl;

import static be.profacile.soinfacile.domain.service.impl.ReglesMetier.*;

import be.profacile.soinfacile.domain.exception.*;
import be.profacile.soinfacile.domain.model.*;
import be.profacile.soinfacile.domain.model.Utilisateur;
import be.profacile.soinfacile.domain.repository.UtilisateurRepository;
import be.profacile.soinfacile.domain.service.UtilisateurService;

import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;

/** Service transactionnel des cas d’utilisation UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class UtilisateurServiceImpl implements UtilisateurService {
    private final UtilisateurRepository utilisateurs;

    public UtilisateurServiceImpl(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    // UML : Acteur inscrit / spécialisation patient, prestataire ou administrateur.
    @Override
    public Utilisateur consulterCompteConnecte(String emailAuthentifie) {
        return utilisateurs
                .findByEmail(identite(emailAuthentifie))
                .orElseThrow(() -> new AccesInterditException("Compte inscrit requis"));
    }
}
