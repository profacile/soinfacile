package be.profacile.soinfacile.domain.service;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.soinfacile.domain.service.impl.*;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;

class ArchitectureServiceTest {
    private static final java.util.Map<Class<?>, Class<?>> SERVICES =
            java.util.Map.ofEntries(
                    java.util.Map.entry(
                            AdministrateurService.class, AdministrateurServiceImpl.class),
                    java.util.Map.entry(DisponibiliteService.class, DisponibiliteServiceImpl.class),
                    java.util.Map.entry(PatientService.class, PatientServiceImpl.class),
                    java.util.Map.entry(PrescriptionService.class, PrescriptionServiceImpl.class),
                    java.util.Map.entry(PrestataireService.class, PrestataireServiceImpl.class),
                    java.util.Map.entry(PrestationService.class, PrestationServiceImpl.class),
                    java.util.Map.entry(ProfessionService.class, ProfessionServiceImpl.class),
                    java.util.Map.entry(TypeSoinService.class, TypeSoinServiceImpl.class),
                    java.util.Map.entry(UtilisateurService.class, UtilisateurServiceImpl.class),
                    java.util.Map.entry(
                            ZoneInterventionService.class, ZoneInterventionServiceImpl.class));

    @Test
    void interfacesEtImplementationsDistinctes() {
        SERVICES.forEach(
                (contrat, impl) -> {
                    assertTrue(contrat.isInterface());
                    assertTrue(contrat.isAssignableFrom(impl));
                    assertEquals(contrat.getSimpleName() + "Impl", impl.getSimpleName());
                    assertEquals(
                            "be.profacile.soinfacile.domain.service.impl", impl.getPackageName());
                });
    }

    @Test
    void servicesIndependantsDuTransportEtDeEntityManager() throws Exception {
        for (Class<?> impl : SERVICES.values()) {
            try (var source =
                    impl.getResourceAsStream("/" + impl.getName().replace('.', '/') + ".class")) {
                assertNotNull(source);
                String code = new String(source.readAllBytes(), StandardCharsets.ISO_8859_1);
                for (String interdit :
                        new String[] {
                            "jakarta/persistence/EntityManager",
                            "jakarta/persistence/PersistenceContext",
                            "be/profacile/soinfacile/rest/",
                            "org/springframework/web/",
                            "UnsupportedOperationException"
                        })
                    assertFalse(code.contains(interdit), impl.getSimpleName() + " : " + interdit);
            }
            for (var champ : impl.getDeclaredFields())
                if (champ.getType().getSimpleName().endsWith("Repository")) {
                    assertTrue(Modifier.isPrivate(champ.getModifiers()));
                    assertTrue(Modifier.isFinal(champ.getModifiers()));
                }
        }
    }
}
