package be.profacile.soinfacile.domain.service.impl;

import static be.profacile.soinfacile.domain.service.impl.ReglesMetier.*;

import be.profacile.soinfacile.domain.exception.AccesInterditException;
import be.profacile.soinfacile.domain.model.Prescription;
import be.profacile.soinfacile.domain.model.Prestation;
import be.profacile.soinfacile.domain.repository.PatientRepository;
import be.profacile.soinfacile.domain.repository.PrescriptionRepository;
import be.profacile.soinfacile.domain.repository.PrestataireRepository;
import be.profacile.soinfacile.domain.repository.PrestationRepository;
import be.profacile.soinfacile.domain.service.PrescriptionService;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class PrescriptionServiceImpl implements PrescriptionService {
    private final PrescriptionRepository prescriptions;
    private final PrestationRepository prestations;
    private final PatientRepository patients;
    private final PrestataireRepository prestataires;

    public PrescriptionServiceImpl(
            PrescriptionRepository prescriptions,
            PrestationRepository prestations,
            PatientRepository patients,
            PrestataireRepository prestataires) {
        this.prescriptions = prescriptions;
        this.prestations = prestations;
        this.patients = patients;
        this.prestataires = prestataires;
    }

    // UML : Extension joindre prescription / confidentialité patient et prestataire affecté.
    @Override
    public Prescription consulterMetadonnees(Long prestationId, String emailAuthentifie) {
        identite(emailAuthentifie);
        Prestation p = reference(prestations.findById(idValide(prestationId)));
        var patient = patients.findByEmail(emailAuthentifie);
        var prestataire = prestataires.findByEmail(emailAuthentifie);
        boolean autorise =
                patient.isPresent() && Objects.equals(patient.get().getId(), p.getPatient().getId())
                        || prestataire.isPresent()
                                && p.getPrestataire() != null
                                && Objects.equals(
                                        prestataire.get().getId(), p.getPrestataire().getId());
        if (!autorise) throw new AccesInterditException("Prescription d’un autre dossier");
        return reference(prescriptions.findByPrestationId(prestationId));
    }
}
