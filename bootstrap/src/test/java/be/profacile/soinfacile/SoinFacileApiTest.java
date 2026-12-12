package be.profacile.soinfacile;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import be.profacile.soinfacile.domain.model.*;
import be.profacile.soinfacile.domain.repository.*;
import be.profacile.soinfacile.domain.service.InitialisationLocaleService;
import be.profacile.soinfacile.local.JwtLocalConfiguration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.*;
import java.util.*;

/**
 * Aucun @Transactional de test : vraies requêtes et logins, commits des services, OSIV désactivé.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
@Import(SoinFacileApiTest.TempsTest.class)
class SoinFacileApiTest {
    static final String PASSWORD = UUID.randomUUID().toString();

    static class HorlogeTest extends Clock {
        Instant maintenant = Instant.parse("2026-12-15T08:00:00Z");

        @Override
        public ZoneId getZone() {
            return ZoneId.of("Europe/Brussels");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return Clock.fixed(maintenant, zone);
        }

        @Override
        public Instant instant() {
            return maintenant;
        }

        void avancer(Duration duree) {
            maintenant = maintenant.plus(duree);
        }
    }

    @TestConfiguration
    static class TempsTest {
        @Bean
        @Primary
        HorlogeTest temps() {
            return new HorlogeTest();
        }
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry r) {
        r.add("soinfacile.demo.password", () -> PASSWORD);
        r.add("spring.datasource.url", () -> "jdbc:h2:mem:soin-local-api;DB_CLOSE_DELAY=-1");
    }

    @Autowired MockMvc mvc;
    @Autowired HorlogeTest temps;
    @Autowired InitialisationLocaleService initialisation;
    @Autowired PasswordEncoder passwords;
    @Autowired JwtEncoder encoder;
    @Autowired JwtDecoder decoder;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired PrestataireRepository prestataires;
    @Autowired PatientRepository patients;
    @Autowired AdministrateurRepository admins;
    @Autowired PrescriptionRepository prescriptions;
    @Autowired PrestationRepository prestations;
    @Autowired ProfessionRepository professions;
    @Autowired TypeSoinRepository soins;
    final ObjectMapper json = new ObjectMapper();
    String admin, patient, prestataire;
    long prestataireId, soinId;
    LocalDate jour;

    @BeforeEach
    void donnees() throws Exception {
        prescriptions.deleteAll();
        prestations.deleteAll();
        prestataires.deleteAll();
        patients.deleteAll();
        admins.deleteAll();
        soins.deleteAll();
        professions.deleteAll();
        temps.maintenant = Instant.parse("2026-12-15T08:00:00Z");
        jour = LocalDate.now(temps);
        initialisation.initialiser(passwords.encode(PASSWORD));
        admin = login("admin@example.invalid");
        patient = login("patient@example.invalid");
        prestataire = login("prestataire@example.invalid");
        prestataireId =
                utilisateurs.findByEmail("prestataire@example.invalid").orElseThrow().getId();
        soinId = soins.findAll().getFirst().getId();
    }

    JsonNode execute(
            MockHttpServletRequestBuilder request, String payload, String token, int attendu)
            throws Exception {
        if (payload != null) request.contentType(MediaType.APPLICATION_JSON).content(payload);
        if (token != null) request.header("Authorization", token);
        var r = mvc.perform(request).andExpect(status().is(attendu)).andReturn().getResponse();
        return r.getContentAsString().isBlank()
                ? json.readTree("null")
                : json.readTree(r.getContentAsString());
    }

    String login(String email) throws Exception {
        return "Bearer "
                + execute(
                                post("/api/auth/login"),
                                "{\"email\":\"" + email + "\",\"motDePasse\":\"" + PASSWORD + "\"}",
                                null,
                                200)
                        .get("accessToken")
                        .asString();
    }

    String demandeJson(LocalDateTime date) {
        return """
        {"prestataireId":%d,"typeSoinId":%d,"dateHeure":"%s","remarques":"Fictif",
        "prescription":{"nomFichier":"exemple-fictif.pdf","referenceStockageProtege":"fictif:demo"}}
        """
                .formatted(prestataireId, soinId, date);
    }

    long demander(LocalDateTime date) throws Exception {
        return execute(post("/api/prestations"), demandeJson(date), patient, 201)
                .get("id")
                .asLong();
    }

    void accepter(long id) throws Exception {
        execute(post("/api/prestations/" + id + "/acceptation"), null, prestataire, 200);
    }

    @Test
    void loginTroisRolesBCryptEtClaims() throws Exception {
        for (var e :
                Map.of(admin, "ADMINISTRATEUR", patient, "PATIENT", prestataire, "PRESTATAIRE")
                        .entrySet()) {
            var compte = execute(get("/api/mon-compte"), null, e.getKey(), 200);
            assertEquals(e.getValue(), compte.get("role").asString());
            assertFalse(compte.has("motDePasse"));
            var jwt = decoder.decode(e.getKey().substring(7));
            assertEquals(
                    900, jwt.getExpiresAt().getEpochSecond() - jwt.getIssuedAt().getEpochSecond());
            assertEquals(List.of(JwtLocalConfiguration.AUDIENCE), jwt.getAudience());
        }
        assertTrue(
                utilisateurs.findAll().stream().allMatch(u -> u.getMotDePasse().startsWith("$2")));
        initialisation.initialiser(passwords.encode(PASSWORD));
        assertEquals(3, utilisateurs.count());
        mvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"email\":\"patient@example.invalid\",\"motDePasse\":\""
                                                + PASSWORD
                                                + "\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"));
    }

    @Test
    void profilPatientEtPatchSansEcrasement() throws Exception {
        var initial = execute(get("/api/mon-profil"), null, patient, 200);
        var modifie =
                execute(
                        patch("/api/mon-profil"),
                        "{\"nom\":\"Nouveau nom\",\"telephone\":\"0123456789\"}",
                        patient,
                        200);
        assertEquals(initial.get("adresseSoins"), modifie.get("adresseSoins"));
        assertEquals(initial.get("codePostal"), modifie.get("codePostal"));
        assertEquals(
                "Nouveau nom",
                patients.findByEmail("patient@example.invalid").orElseThrow().getNom());
        assertEquals(
                "0123456789",
                patients.findByEmail("patient@example.invalid").orElseThrow().getTelephone());
        execute(patch("/api/mon-profil"), "{}", patient, 200);
        execute(
                patch("/api/mon-profil"),
                "{\"nom\":\"Interdit\",\"codePostal\":\"abc\"}",
                patient,
                400);
        assertEquals(
                "Nouveau nom",
                patients.findByEmail("patient@example.invalid").orElseThrow().getNom());
        execute(patch("/api/mon-profil"), "{\"role\":\"ADMINISTRATEUR\"}", patient, 400);
        execute(get("/api/mon-profil"), null, prestataire, 403);
        execute(patch("/api/mon-profil"), "{}", admin, 403);
    }

    @Test
    void zonesDuPrestataireEtValidation() throws Exception {
        assertEquals(1, execute(get("/api/mes-zones"), null, prestataire, 200).size());
        execute(post("/api/mes-zones"), "{\"codePostal\":\"2000\"}", prestataire, 201);
        assertEquals(2, execute(get("/api/mes-zones"), null, prestataire, 200).size());
        execute(post("/api/mes-zones"), "{\"codePostal\":\"abc\"}", prestataire, 400);
        execute(get("/api/mes-zones"), null, patient, 403);
        execute(post("/api/mes-zones"), "{\"codePostal\":\"3000\"}", admin, 403);
    }

    @Test
    void parcoursDemandePrescriptionAcceptationCloture() throws Exception {
        long id = demander(jour.atTime(10, 0));
        accepter(id);
        execute(
                post("/api/prestations/" + id + "/cloture"),
                "{\"notePassage\":\"Note strictement fictive\"}",
                prestataire,
                409);
        temps.avancer(Duration.ofHours(2));
        mvc.perform(
                        post("/api/prestations/" + id + "/cloture")
                                .header("Authorization", prestataire)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"notePassage\":\"Note strictement fictive\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.statut").value("REALISEE"))
                .andExpect(jsonPath("$.notePassage").value("Note strictement fictive"));
        assertEquals(StatutPrestation.REALISEE, prestations.findById(id).orElseThrow().getStatut());
        assertEquals(
                "Note strictement fictive",
                prestations.findById(id).orElseThrow().getNotePassage());
        for (String acteur : List.of(patient, prestataire)) {
            var liste = execute(get("/api/mes-prestations"), null, acteur, 200);
            assertFalse(liste.toString().contains("Note strictement"));
            assertFalse(liste.get(0).has("notePassage"));
        }
        var planning =
                execute(
                        get("/api/mon-planning")
                                .param("debut", jour.toString())
                                .param("fin", jour.toString()),
                        null,
                        prestataire,
                        200);
        assertFalse(planning.toString().contains("Note strictement"));
        execute(
                post("/api/prestations/" + id + "/cloture"),
                "{\"notePassage\":\"Nouvelle note\"}",
                prestataire,
                409);
        execute(post("/api/prestations/" + id + "/annulation"), null, patient, 409);
    }

    @Test
    void prescriptionMetadonneesPriveesSansReferenceStockage() throws Exception {
        long id = demander(jour.atTime(10, 0));
        for (String acteur : List.of(patient, prestataire))
            mvc.perform(
                            get("/api/prestations/" + id + "/prescription")
                                    .header("Authorization", acteur))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Cache-Control", "no-store"))
                    .andExpect(jsonPath("$.nomFichier").value("exemple-fictif.pdf"))
                    .andExpect(jsonPath("$.prestationId").value(id))
                    .andExpect(jsonPath("$.cheminChiffre").doesNotExist())
                    .andExpect(jsonPath("$.referenceStockageProtege").doesNotExist());
        execute(get("/api/prestations/" + id + "/prescription"), null, admin, 403);
        execute(get("/api/prestations/" + id + "/prescription"), null, null, 401);
    }

    @Test
    void autrePatientEtPrestataireNeVoientNiNeModifientLeDossier() throws Exception {
        long id = demander(jour.atTime(10, 0));
        accepter(id);
        Patient p = new Patient();
        p.setNom("Autre");
        p.setPrenom("Patient");
        p.setAdresseSoins("Adresse fictive");
        p.setCodePostal("1000");
        p.setEmail("autre-patient@example.invalid");
        p.setRole(RoleUtilisateur.PATIENT);
        p.setMotDePasse(passwords.encode(PASSWORD));
        patients.saveAndFlush(p);
        Prestataire a = new Prestataire();
        a.setNom("Autre");
        a.setPrenom("Prestataire");
        a.setNumeroProfessionnel("FICTIF-AUTRE");
        a.setStatutCompte(StatutCompte.VALIDE);
        a.setProfession(professions.findAll().getFirst());
        a.setEmail("autre-prestataire@example.invalid");
        a.setRole(RoleUtilisateur.PRESTATAIRE);
        a.setMotDePasse(passwords.encode(PASSWORD));
        prestataires.saveAndFlush(a);
        String autrePatient = login(p.getEmail()), autrePrestataire = login(a.getEmail());
        for (String acteur : List.of(autrePatient, autrePrestataire)) {
            execute(get("/api/prestations/" + id + "/prescription"), null, acteur, 403);
            assertTrue(execute(get("/api/mes-prestations"), null, acteur, 200).isEmpty());
        }
        execute(post("/api/prestations/" + id + "/annulation"), null, autrePatient, 403);
        temps.avancer(Duration.ofHours(2));
        execute(
                post("/api/prestations/" + id + "/cloture"),
                "{\"notePassage\":\"Interdite\"}",
                autrePrestataire,
                403);
        assertEquals(StatutPrestation.ACCEPTEE, prestations.findById(id).orElseThrow().getStatut());
        assertNull(prestations.findById(id).orElseThrow().getNotePassage());
    }

    @Test
    void seuilAnnulationExactement24HeuresEtMoinsDe24Heures() throws Exception {
        long exactement = demander(LocalDateTime.now(temps).plusHours(24));
        assertFalse(
                execute(post("/api/prestations/" + exactement + "/annulation"), null, patient, 200)
                        .get("annulationTardive")
                        .asBoolean());
        long tardive = demander(LocalDateTime.now(temps).plusHours(24).minusSeconds(1));
        assertTrue(
                execute(post("/api/prestations/" + tardive + "/annulation"), null, patient, 200)
                        .get("annulationTardive")
                        .asBoolean());
        execute(post("/api/prestations/" + tardive + "/annulation"), null, patient, 409);
        assertEquals(2, prestations.count());
        assertEquals(2, prescriptions.count());
    }

    @Test
    void clotureExigePrestataireNoteEtEtatValides() throws Exception {
        long id = demander(jour.atTime(10, 0));
        execute(
                post("/api/prestations/" + id + "/cloture"),
                "{\"notePassage\":\"Note\"}",
                prestataire,
                409);
        accepter(id);
        temps.avancer(Duration.ofHours(2));
        execute(
                post("/api/prestations/" + id + "/cloture"),
                "{\"notePassage\":\"Note\"}",
                patient,
                403);
        execute(post("/api/prestations/" + id + "/cloture"), "{}", prestataire, 400);
        execute(
                post("/api/prestations/" + id + "/cloture"),
                "{\"notePassage\":\" \"}",
                prestataire,
                400);
        execute(
                post("/api/prestations/" + id + "/cloture"),
                "{\"notePassage\":\"Note\",\"statut\":\"REALISEE\"}",
                prestataire,
                400);
        assertNull(prestations.findById(id).orElseThrow().getNotePassage());
        execute(post("/api/prestations/" + id + "/annulation"), null, patient, 409);
    }

    @Test
    void prescriptionRequiseEtPasDUrlPublique() throws Exception {
        String sansPrescription =
                "{\"prestataireId\":"
                        + prestataireId
                        + ",\"typeSoinId\":"
                        + soinId
                        + ",\"dateHeure\":\""
                        + jour.atTime(10, 0)
                        + "\"}";
        execute(post("/api/prestations"), sansPrescription, patient, 400);
        execute(
                post("/api/prestations"),
                demandeJson(jour.atTime(10, 0))
                        .replace("fictif:demo", "https://example.invalid/document"),
                patient,
                400);
        assertEquals(0, prestations.count());
        assertEquals(0, prescriptions.count());
    }

    @Test
    void ressourcesAbsentesEtFormatsInvalides() throws Exception {
        execute(get("/api/prestations/999999999/prescription"), null, patient, 404);
        execute(post("/api/prestations/999999999/annulation"), null, patient, 404);
        execute(
                post("/api/prestations/999999999/cloture"),
                "{\"notePassage\":\"Note\"}",
                prestataire,
                404);
        execute(get("/api/prestations/-1/prescription"), null, patient, 400);
        execute(post("/api/prestations/-1/annulation"), null, patient, 400);
        execute(patch("/api/mon-profil"), "{\"nom\":", patient, 400);
    }

    @Test
    void loginEtRoutesPriveesExigentIdentifiantsEtJetonValides() throws Exception {
        for (String route :
                List.of(
                        "/api/mon-compte",
                        "/api/mon-profil",
                        "/api/mes-zones",
                        "/api/mes-prestations")) execute(get(route), null, null, 401);
        execute(
                post("/api/auth/login"),
                "{\"email\":\"patient@example.invalid\",\"motDePasse\":\"incorrect\"}",
                null,
                401);
        execute(
                post("/api/auth/login"),
                "{\"email\":\"absent@example.invalid\",\"motDePasse\":\"incorrect\"}",
                null,
                401);
        execute(post("/api/auth/login"), "{}", null, 400);
        execute(
                post("/api/auth/login"),
                "{\"email\":\"patient@example.invalid\",\"motDePasse\":\"incorrect\",\"role\":\"ADMINISTRATEUR\"}",
                null,
                400);
        execute(get("/api/mon-compte"), null, "Bearer invalide", 401);
        for (Instant expiration :
                List.of(Instant.now().plusSeconds(120), Instant.now().minusSeconds(300))) {
            var claims =
                    JwtClaimsSet.builder()
                            .issuer(JwtLocalConfiguration.ISSUER)
                            .audience(
                                    List.of(
                                            expiration.isAfter(Instant.now())
                                                    ? "autre"
                                                    : JwtLocalConfiguration.AUDIENCE))
                            .subject("patient@example.invalid")
                            .issuedAt(Instant.now().minusSeconds(600))
                            .expiresAt(expiration)
                            .build();
            String token =
                    encoder.encode(
                                    JwtEncoderParameters.from(
                                            JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                            .getTokenValue();
            execute(get("/api/mon-compte"), null, "Bearer " + token, 401);
        }
        execute(get("/api/inconnue"), null, patient, 404);
    }
}
