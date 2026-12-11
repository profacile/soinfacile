package be.profacile.soinfacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

class ArchitectureRestTest {
    @Test
    void transportSansAccesDirectALaBase() throws Exception {
        for (Class<?> classe :
                new Class<?>[] {
                    be.profacile.soinfacile.rest.mapper.DisponibiliteMapper.class,
                    be.profacile.soinfacile.rest.mapper.PatientMapper.class,
                    be.profacile.soinfacile.rest.mapper.PrescriptionMapper.class,
                    be.profacile.soinfacile.rest.mapper.PrestataireMapper.class,
                    be.profacile.soinfacile.rest.mapper.PrestationMapper.class,
                    be.profacile.soinfacile.rest.mapper.ProfessionMapper.class,
                    be.profacile.soinfacile.rest.mapper.TypeSoinMapper.class,
                    be.profacile.soinfacile.rest.mapper.UtilisateurMapper.class,
                    be.profacile.soinfacile.rest.mapper.ZoneInterventionMapper.class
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
                    be.profacile.soinfacile.rest.dto.response.DisponibiliteResponse.class,
                    be.profacile.soinfacile.rest.dto.response.PatientResponse.class,
                    be.profacile.soinfacile.rest.dto.response.PrescriptionResponse.class,
                    be.profacile.soinfacile.rest.dto.response.PrestataireResponse.class,
                    be.profacile.soinfacile.rest.dto.response.PrestationResponse.class,
                    be.profacile.soinfacile.rest.dto.response.ProfessionResponse.class,
                    be.profacile.soinfacile.rest.dto.response.TypeSoinResponse.class,
                    be.profacile.soinfacile.rest.dto.response.UtilisateurResponse.class,
                    be.profacile.soinfacile.rest.dto.response.ZoneInterventionResponse.class
                }) {
            assertTrue(dto.isRecord());
            for (var composant : dto.getRecordComponents()) {
                String nom = composant.getName().toLowerCase();
                for (String interdit :
                        new String[] {"motdepasse", "password", "cheminchiffre", "consignesacces"})
                    assertFalse(nom.contains(interdit), dto.getSimpleName() + "." + nom);
                assertFalse(
                        composant.getType().isAnnotationPresent(jakarta.persistence.Entity.class));
                assertFalse(
                        composant
                                .getGenericType()
                                .getTypeName()
                                .matches(".*<(?:.*domain.model.*)>.*"));
            }
        }
    }
}
