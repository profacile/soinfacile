package be.profacile.soinfacile.domain.service.impl;

import static be.profacile.soinfacile.domain.service.impl.ReglesMetier.*;

import be.profacile.soinfacile.domain.exception.AccesInterditException;
import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.domain.model.StatutCompte;
import be.profacile.soinfacile.domain.repository.AdministrateurRepository;
import be.profacile.soinfacile.domain.repository.PrestataireRepository;
import be.profacile.soinfacile.domain.service.AdministrateurService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class AdministrateurServiceImpl implements AdministrateurService {
    private final AdministrateurRepository administrateurs;
    private final PrestataireRepository prestataires;

    public AdministrateurServiceImpl(
            AdministrateurRepository administrateurs, PrestataireRepository prestataires) {
        this.administrateurs = administrateurs;
        this.prestataires = prestataires;
    }

    // UML : États compte EN_ATTENTE → VALIDE / validation manuelle.
    @Override
    @Transactional
    public Prestataire validerPrestataire(Long id, String emailAuthentifie) {
        administrateurs
                .findByEmail(identite(emailAuthentifie))
                .orElseThrow(() -> new AccesInterditException("Administrateur requis"));
        Prestataire a = reference(prestataires.findForModification(idValide(id)));
        etat(a.getStatutCompte() == StatutCompte.EN_ATTENTE, "Compte déjà traité");
        exiger(
                a.getProfession() != null
                        && a.getNumeroProfessionnel() != null
                        && !a.getNumeroProfessionnel().isBlank(),
                "Profession et numéro professionnel requis");
        a.setStatutCompte(StatutCompte.VALIDE);
        return prestataires.saveAndFlush(a);
    }
}
