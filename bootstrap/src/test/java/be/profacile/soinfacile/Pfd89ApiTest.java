package be.profacile.soinfacile;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import be.profacile.soinfacile.domain.model.*;
import be.profacile.soinfacile.domain.repository.*;
import be.profacile.soinfacile.domain.service.*;
import be.profacile.soinfacile.rest.mapper.*;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.*;
import java.util.*;

import javax.crypto.spec.SecretKeySpec;

/** HTTP réel via MockMvc, signature JWT vérifiée et base H2, OSIV désactivé. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(Pfd89ApiTest.JetonsTest.class)
class Pfd89ApiTest {
    @TestConfiguration
    static class JetonsTest {
        private final SecretKeySpec key = new SecretKeySpec(new byte[32], "HmacSHA256");

        @Bean
        JwtDecoder decoderTest() {
            var decoder =
                    NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
            decoder.setJwtValidator(
                    JwtValidators.createDefaultWithIssuer("https://issuer.example.invalid"));
            return decoder;
        }

        @Bean
        JwtEncoder encoderTest() {
            return new NimbusJwtEncoder(new ImmutableSecret<>(key));
        }
    }

    @Autowired PatientRepository patients;
    @Autowired PrestataireRepository prestataires;
    @Autowired ProfessionRepository professions;
    @Autowired TypeSoinRepository soins;
    @Autowired DisponibiliteRepository plages;
    @Autowired ZoneInterventionRepository zones;
    @Autowired PrestationRepository prestations;
    @Autowired PrestationService service;
    @Autowired DisponibiliteService disponibilites;
    @Autowired PrescriptionService prescriptions;
    @Autowired PrestataireService recherche;
    @Autowired PrescriptionMapper prescriptionMapper;
    @Autowired MockMvc mvc;
    @Autowired JwtEncoder encoder;
    @Autowired AdministrateurRepository administrateurs;
    @Autowired TypeSoinMapper soinMapper;
    String adminEmail;
    @Autowired PrestationMapper prestationMapper;
    @Autowired PlatformTransactionManager transactions;
    String patientEmail, prestataireEmail;
    Long patientId, prestataireId, soinId;
    LocalDateTime date;

    @BeforeEach
    void donnees() {
        adminEmail = "admin-" + UUID.randomUUID() + "@example.invalid";
        patientEmail = "patient-" + UUID.randomUUID() + "@example.invalid";
        prestataireEmail = "prestataire-" + UUID.randomUUID() + "@example.invalid";
        date = LocalDate.now().plusDays(3).atTime(10, 0);
        new TransactionTemplate(transactions)
                .executeWithoutResult(
                        tx -> {
                            Administrateur admin = new Administrateur();
                            commun(admin, adminEmail, RoleUtilisateur.ADMINISTRATEUR);
                            administrateurs.saveAndFlush(admin);
                            Profession profession = new Profession();
                            profession.setLibelle("Profession-" + UUID.randomUUID());
                            profession = professions.saveAndFlush(profession);
                            Patient p = new Patient();
                            commun(p, patientEmail, RoleUtilisateur.PATIENT);
                            p.setNom("Patient");
                            p.setPrenom("Test");
                            p.setAdresseSoins("Adresse fictive");
                            p.setCodePostal("1000");
                            patientId = patients.saveAndFlush(p).getId();
                            Prestataire a = new Prestataire();
                            commun(a, prestataireEmail, RoleUtilisateur.PRESTATAIRE);
                            a.setNom("Prestataire");
                            a.setPrenom("Test");
                            a.setNumeroProfessionnel(
                                    "FICTIF-" + UUID.randomUUID().toString().substring(0, 12));
                            a.setStatutCompte(StatutCompte.VALIDE);
                            a.setProfession(profession);
                            a = prestataires.saveAndFlush(a);
                            prestataireId = a.getId();
                            ZoneIntervention z = new ZoneIntervention();
                            z.setCodePostal("1000");
                            z.setPrestataire(a);
                            zones.saveAndFlush(z);
                            Disponibilite d = new Disponibilite();
                            d.setPrestataire(a);
                            d.setJour(JourSemaine.values()[date.getDayOfWeek().getValue() - 1]);
                            d.setHeureDebut(LocalTime.of(9, 0));
                            d.setHeureFin(LocalTime.of(17, 0));
                            plages.saveAndFlush(d);
                            TypeSoin soin = new TypeSoin();
                            soin.setLibelle("Soin-" + UUID.randomUUID());
                            soin.setDureeMinutes(30);
                            soin.setPrescriptionRequise(true);
                            soin.setProfessions(new HashSet<>(Set.of(profession)));
                            soinId = soins.saveAndFlush(soin).getId();
                        });
    }

    void commun(Utilisateur u, String email, RoleUtilisateur role) {
        u.setEmail(email);
        u.setRole(role);
        u.setMotDePasse("fictif-test");
    }

    String bearer(String email) {
        var claims =
                JwtClaimsSet.builder()
                        .issuer("https://issuer.example.invalid")
                        .subject(email)
                        .issuedAt(Instant.now())
                        .expiresAt(Instant.now().plusSeconds(120))
                        .build();
        return "Bearer "
                + encoder.encode(
                                JwtEncoderParameters.from(
                                        JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                        .getTokenValue();
    }

    Long demandeHttp(LocalDateTime horaire) throws Exception {
        String json =
                """
                {"prestataireId":%d,"typeSoinId":%d,"dateHeure":"%s",
                 "prescription":{"nomFichier":"test-fictif.pdf","referenceStockageProtege":"fictif:demo"}}
                """
                        .formatted(prestataireId, soinId, horaire);
        var r =
                mvc.perform(
                                post("/api/prestations")
                                        .header("Authorization", bearer(patientEmail))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(json))
                        .andExpect(status().isCreated())
                        .andExpect(header().string("Location", "/api/mes-prestations"))
                        .andExpect(jsonPath("$.statut").value("DEMANDEE"))
                        .andExpect(jsonPath("$.dureeMinutes").value(30))
                        .andExpect(jsonPath("$.prescription").doesNotExist())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        return new tools.jackson.databind.ObjectMapper().readTree(r).get("id").asLong();
    }

    @Test
    void referentielsEtRecherchePublicsSansDonneesDeCompte() throws Exception {
        mvc.perform(get("/api/professions")).andExpect(status().isOk());
        mvc.perform(get("/api/types-soins"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].professions").isArray());
        mvc.perform(
                        get("/api/prestataires")
                                .param("typeSoinId", soinId.toString())
                                .param("codePostal", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(prestataireId))
                .andExpect(jsonPath("$[0].profession").isString())
                .andExpect(jsonPath("$[0].email").doesNotExist())
                .andExpect(jsonPath("$[0].motDePasse").doesNotExist())
                .andExpect(jsonPath("$[0].numeroProfessionnel").doesNotExist());
    }

    @Test
    void filtresInvalidesEtAbsents() throws Exception {
        mvc.perform(get("/api/prestataires")).andExpect(status().isBadRequest());
        for (String code : List.of("abc", "10000"))
            mvc.perform(
                            get("/api/prestataires")
                                    .param("typeSoinId", soinId.toString())
                                    .param("codePostal", code))
                    .andExpect(status().isBadRequest());
        mvc.perform(
                        get("/api/prestataires")
                                .param("typeSoinId", soinId.toString())
                                .param("codePostal", "1000")
                                .param("taille", "101"))
                .andExpect(status().isBadRequest());
        mvc.perform(
                        get("/api/prestataires")
                                .param("typeSoinId", "999999999")
                                .param("codePostal", "1000"))
                .andExpect(status().isNotFound());
        mvc.perform(
                        get("/api/prestataires")
                                .param("typeSoinId", soinId.toString())
                                .param("codePostal", "9999"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void creationReferentielsReserveeAdministrateur() throws Exception {
        String profession = "Profession HTTP " + UUID.randomUUID().toString().substring(0, 8);
        String payload = "{\"libelle\":\"" + profession + "\"}";
        mvc.perform(
                        post("/api/professions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                .andExpect(status().isUnauthorized());
        mvc.perform(
                        post("/api/professions")
                                .header("Authorization", bearer(patientEmail))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                .andExpect(status().isForbidden());
        mvc.perform(
                        post("/api/professions")
                                .header("Authorization", bearer(adminEmail))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));
        mvc.perform(
                        post("/api/professions")
                                .header("Authorization", bearer(adminEmail))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                .andExpect(status().isConflict());
        Long professionId = professions.findByLibelleIgnoreCase(profession).orElseThrow().getId();
        String soin =
                "{\"libelle\":\"Soin HTTP "
                        + UUID.randomUUID()
                        + "\",\"prescriptionRequise\":false,\"dureeMinutes\":20,\"professionIds\":["
                        + professionId
                        + "]}";
        mvc.perform(
                        post("/api/types-soins")
                                .header("Authorization", bearer(adminEmail))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(soin))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.professions[0].id").value(professionId));
        mvc.perform(
                        post("/api/types-soins")
                                .header("Authorization", bearer(adminEmail))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(soin.replace(professionId.toString(), "999999999")))
                .andExpect(status().isNotFound());
        mvc.perform(
                        post("/api/types-soins")
                                .header("Authorization", bearer(adminEmail))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void validationCompteEtDroits() throws Exception {
        new TransactionTemplate(transactions)
                .executeWithoutResult(
                        tx -> {
                            var a = prestataires.findById(prestataireId).orElseThrow();
                            a.setStatutCompte(StatutCompte.EN_ATTENTE);
                            prestataires.saveAndFlush(a);
                        });
        String url = "/api/prestataires/" + prestataireId + "/validation";
        mvc.perform(post(url)).andExpect(status().isUnauthorized());
        mvc.perform(post(url).header("Authorization", bearer(prestataireEmail)))
                .andExpect(status().isForbidden());
        mvc.perform(post(url).header("Authorization", bearer(adminEmail)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statutCompte").value("VALIDE"));
        mvc.perform(post(url).header("Authorization", bearer(adminEmail)))
                .andExpect(status().isConflict());
        mvc.perform(
                        post("/api/prestataires/999999999/validation")
                                .header("Authorization", bearer(adminEmail)))
                .andExpect(status().isNotFound());
    }

    @Test
    void demandeAcceptationPlanningEtConflits() throws Exception {
        Long id = demandeHttp(date);
        String url = "/api/prestations/" + id + "/acceptation";
        mvc.perform(post(url)).andExpect(status().isUnauthorized());
        mvc.perform(post(url).header("Authorization", bearer(patientEmail)))
                .andExpect(status().isForbidden());
        mvc.perform(post(url).header("Authorization", bearer(prestataireEmail)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("ACCEPTEE"));
        assertEquals(StatutPrestation.ACCEPTEE, prestations.findById(id).orElseThrow().getStatut());
        mvc.perform(post(url).header("Authorization", bearer(prestataireEmail)))
                .andExpect(status().isConflict());
        mvc.perform(
                        get("/api/mon-planning")
                                .header("Authorization", bearer(prestataireEmail))
                                .param("debut", date.toLocalDate().toString())
                                .param("fin", date.toLocalDate().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].notePassage").doesNotExist());
        mvc.perform(
                        get("/api/mon-planning")
                                .header("Authorization", bearer(patientEmail))
                                .param("debut", date.toLocalDate().toString())
                                .param("fin", date.toLocalDate().toString()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/mes-prestations").header("Authorization", bearer(patientEmail)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));
        mvc.perform(
                        put("/api/mes-disponibilites")
                                .header("Authorization", bearer(prestataireEmail))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"plages\":[]}"))
                .andExpect(status().isConflict());
        assertEquals(1, plages.findByPrestataireId(prestataireId).size());
    }

    @Test
    void refusReserveAuDestinataireEtConserveHistorique() throws Exception {
        Long id = demandeHttp(date);
        mvc.perform(
                        post("/api/prestations/" + id + "/refus")
                                .header("Authorization", bearer(patientEmail)))
                .andExpect(status().isForbidden());
        mvc.perform(
                        post("/api/prestations/" + id + "/refus")
                                .header("Authorization", bearer(prestataireEmail)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("REFUSEE"));
        assertTrue(prestations.existsById(id));
        mvc.perform(
                        post("/api/prestations/" + id + "/acceptation")
                                .header("Authorization", bearer(prestataireEmail)))
                .andExpect(status().isConflict());
        mvc.perform(
                        post("/api/prestations/999999999/refus")
                                .header("Authorization", bearer(prestataireEmail)))
                .andExpect(status().isNotFound());
    }

    @Test
    void remplacementPlagesValideEtErreursSansEffetDeBord() throws Exception {
        String url = "/api/mes-disponibilites";
        for (String json :
                List.of(
                        "{}",
                        "{\"plages\":[null]}",
                        "{\"plages\":[{\"jour\":\"LUNDI\",\"heureDebut\":\"18:00\",\"heureFin\":\"09:00\"}]}",
                        "{\"plages\":[{}]}")) {
            mvc.perform(
                            put(url).header("Authorization", bearer(prestataireEmail))
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(json))
                    .andExpect(status().isBadRequest());
            assertEquals(1, plages.findByPrestataireId(prestataireId).size());
        }
        String json =
                "{\"plages\":[{\"jour\":\"LUNDI\",\"heureDebut\":\"09:00\",\"heureFin\":\"12:00\"}]}";
        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isUnauthorized());
        mvc.perform(
                        put(url).header("Authorization", bearer(patientEmail))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                .andExpect(status().isForbidden());
        mvc.perform(
                        put(url).header("Authorization", bearer(prestataireEmail))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].jour").value("LUNDI"));
        mvc.perform(
                        put(url).header("Authorization", bearer(prestataireEmail))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"plages\":[]}"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
        assertTrue(plages.findByPrestataireId(prestataireId).isEmpty());
    }

    @Test
    void autrePrestataireNePeutNiDeciderNiVoirLePlanning() throws Exception {
        Long id = demandeHttp(date);
        String autreEmail = "autre-" + UUID.randomUUID() + "@example.invalid";
        new TransactionTemplate(transactions)
                .executeWithoutResult(
                        tx -> {
                            var autre = new Prestataire();
                            commun(autre, autreEmail, RoleUtilisateur.PRESTATAIRE);
                            autre.setNom("Autre");
                            autre.setPrenom("Test");
                            autre.setNumeroProfessionnel(
                                    "FICTIF-" + UUID.randomUUID().toString().substring(0, 12));
                            autre.setProfession(
                                    prestataires
                                            .findById(prestataireId)
                                            .orElseThrow()
                                            .getProfession());
                            autre.setStatutCompte(StatutCompte.VALIDE);
                            prestataires.saveAndFlush(autre);
                        });
        for (String action : List.of("acceptation", "refus"))
            mvc.perform(
                            post("/api/prestations/" + id + "/" + action)
                                    .header("Authorization", bearer(autreEmail)))
                    .andExpect(status().isForbidden());
        assertEquals(StatutPrestation.DEMANDEE, prestations.findById(id).orElseThrow().getStatut());
        mvc.perform(
                        get("/api/mon-planning")
                                .header("Authorization", bearer(autreEmail))
                                .param("debut", date.toLocalDate().toString())
                                .param("fin", date.toLocalDate().toString()))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
        mvc.perform(get("/api/mes-prestations").header("Authorization", bearer(autreEmail)))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void demandesInvalidesEtJetonsInvalidesNeModifientPasLaBase() throws Exception {
        long avant = prestations.count();
        mvc.perform(
                        post("/api/prestations")
                                .header("Authorization", bearer(patientEmail))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(
                        post("/api/prestations")
                                .header("Authorization", "Bearer invalide")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(
                        post("/api/prestations/-1/acceptation")
                                .header("Authorization", bearer(prestataireEmail)))
                .andExpect(status().isBadRequest());
        assertEquals(avant, prestations.count());
        mvc.perform(
                        get("/api/mon-planning")
                                .header("Authorization", bearer(prestataireEmail))
                                .param("debut", "pas-une-date")
                                .param("fin", "2026-12-18"))
                .andExpect(status().isBadRequest());
    }
}
