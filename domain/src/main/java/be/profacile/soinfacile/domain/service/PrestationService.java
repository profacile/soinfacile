package be.profacile.soinfacile.domain.service;

import be.profacile.soinfacile.domain.model.Prescription;
import be.profacile.soinfacile.domain.model.Prestation;
import java.util.List;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface PrestationService {

    /** UC demande / activité éligibilité et prescription / état DEMANDEE. */
    Prestation demander(Prestation donnees, Long prestataireId, Long typeSoinId, Prescription prescription, String emailAuthentifie);

    /** UC suivi patient/prestataire / périmètres distincts. */
    List<Prestation> rechercherAccessibles(String emailAuthentifie);

    /** États DEMANDEE → ACCEPTEE / décision du destinataire. */
    Prestation accepter(Long id, String emailAuthentifie);

    /** États DEMANDEE → REFUSEE / acteur prestataire affecté. */
    Prestation refuser(Long id, String emailAuthentifie);

    /** États DEMANDEE/ACCEPTEE → ANNULEE / garde moins de 24h. */
    Prestation annuler(Long id, String emailAuthentifie);

    /** États ACCEPTEE → REALISEE / garde note de passage. */
    Prestation cloturer(Long id, String notePassage, String emailAuthentifie);
}
