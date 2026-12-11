package be.profacile.soinfacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.soinfacile.rest.dto.request.*;

import jakarta.validation.*;

import org.junit.jupiter.api.*;

class ContratsDtoTest {
    static ValidatorFactory factory;
    static Validator validator;

    @BeforeAll
    static void validation() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void fermer() {
        factory.close();
    }

    @Test
    void prescriptionImbriqueeEstValideeEtNePeutPasEtreUneUrlPublique() {
        var r =
                new CreationPrestationRequest(
                        1L,
                        2L,
                        java.time.LocalDateTime.now().plusDays(2),
                        null,
                        new CreationPrescriptionFictiveRequest(
                                "test.pdf", "https://example.invalid/test"));
        assertFalse(validator.validate(r).isEmpty());
        var bon =
                new CreationPrestationRequest(
                        1L,
                        2L,
                        java.time.LocalDateTime.now().plusDays(2),
                        null,
                        new CreationPrescriptionFictiveRequest("test.pdf", "fictif:exemple"));
        assertTrue(validator.validate(bon).isEmpty());
        var entity = new PrestationMapper().toEntity(bon);
        assertNull(entity.getPatient());
        assertNull(entity.getPrestataire());
        assertNull(entity.getTypeSoin());
        assertNull(entity.getId());
    }

    @Test
    void patchPatientNePermetPasLesChampsDeSecurite() {
        for (var c : ModificationPatientRequest.class.getRecordComponents())
            assertFalse(
                    java.util.Set.of("email", "role", "motDePasse", "id").contains(c.getName()));
    }
}
