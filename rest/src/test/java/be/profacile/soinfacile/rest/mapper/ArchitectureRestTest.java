package be.profacile.soinfacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.soinfacile.rest.controller.AuthentificationController;
import be.profacile.soinfacile.rest.controller.CompteController;
import be.profacile.soinfacile.rest.controller.DisponibiliteController;
import be.profacile.soinfacile.rest.controller.PatientController;
import be.profacile.soinfacile.rest.controller.PlanningController;
import be.profacile.soinfacile.rest.controller.PrescriptionController;
import be.profacile.soinfacile.rest.controller.PrestataireController;
import be.profacile.soinfacile.rest.controller.PrestationController;
import be.profacile.soinfacile.rest.controller.ProfessionController;
import be.profacile.soinfacile.rest.controller.TypeSoinController;
import be.profacile.soinfacile.rest.controller.ValidationPrestataireController;
import be.profacile.soinfacile.rest.controller.ZoneInterventionController;
import be.profacile.soinfacile.rest.dto.response.CloturePrestationResponse;
import be.profacile.soinfacile.rest.dto.response.DisponibiliteResponse;
import be.profacile.soinfacile.rest.dto.response.PatientResponse;
import be.profacile.soinfacile.rest.dto.response.PrescriptionResponse;
import be.profacile.soinfacile.rest.dto.response.PrestataireResponse;
import be.profacile.soinfacile.rest.dto.response.PrestationResponse;
import be.profacile.soinfacile.rest.dto.response.ProfessionResponse;
import be.profacile.soinfacile.rest.dto.response.TypeSoinResponse;
import be.profacile.soinfacile.rest.dto.response.UtilisateurResponse;
import be.profacile.soinfacile.rest.dto.response.ZoneInterventionResponse;

import jakarta.persistence.Entity;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

class ArchitectureRestTest {
    @Test
    void transportSansAccesDirectALaBase() throws Exception {
        for (Class<?> classe :
                new Class<?>[] {
                    AuthentificationController.class,
                    CompteController.class,
                    PatientController.class,
                    PrescriptionController.class,
                    ZoneInterventionController.class,
                    AuthentificationMapper.class,
                    ProfessionController.class,
                    TypeSoinController.class,
                    PrestataireController.class,
                    ValidationPrestataireController.class,
                    PlanningController.class,
                    DisponibiliteController.class,
                    PrestationController.class,
                    DisponibiliteMapper.class,
                    PatientMapper.class,
                    PrescriptionMapper.class,
                    PrestataireMapper.class,
                    PrestationMapper.class,
                    ProfessionMapper.class,
                    TypeSoinMapper.class,
                    UtilisateurMapper.class,
                    ZoneInterventionMapper.class
                }) {
            try (var source =
                    classe.getResourceAsStream(
                            "/" + classe.getName().replace('.', '/') + ".class")) {
                assertNotNull(source);
                String code = new String(source.readAllBytes(), StandardCharsets.ISO_8859_1);
                assertFalse(
                        code.contains("be/profacile/soinfacile/domain/repository/"),
                        classe.getSimpleName());
                assertFalse(
                        code.contains("jakarta/persistence/EntityManager"), classe.getSimpleName());
            }
        }
    }

    @Test
    void reponsesSansEntitesNiSecrets() {
        for (Class<?> dto :
                new Class<?>[] {
                    CloturePrestationResponse.class,
                    DisponibiliteResponse.class,
                    PatientResponse.class,
                    PrescriptionResponse.class,
                    PrestataireResponse.class,
                    PrestationResponse.class,
                    ProfessionResponse.class,
                    TypeSoinResponse.class,
                    UtilisateurResponse.class,
                    ZoneInterventionResponse.class
                }) {
            assertTrue(dto.isRecord());
            for (var composant : dto.getRecordComponents()) {
                String nom = composant.getName().toLowerCase();
                for (String interdit :
                        new String[] {"motdepasse", "password", "cheminchiffre", "consignesacces"})
                    assertFalse(nom.contains(interdit), dto.getSimpleName() + "." + nom);
                assertFalse(composant.getType().isAnnotationPresent(Entity.class));
                assertFalse(
                        composant
                                .getGenericType()
                                .getTypeName()
                                .matches(".*<(?:.*domain.model.*)>.*"));
            }
        }
    }
}
