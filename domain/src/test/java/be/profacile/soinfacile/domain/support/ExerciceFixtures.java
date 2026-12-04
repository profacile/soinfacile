package be.profacile.soinfacile.domain.support;

import be.profacile.soinfacile.domain.model.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Fixtures fictives et vérification des effets, sans implémenter les services. */
public final class ExerciceFixtures {
    private ExerciceFixtures() {
    }
    public static final String EMAIL="compte@example.invalid";
    public static <T> T id(T entity,long value) {
        try {
            Class<?> type=entity.getClass();
            while(type!=null){
                try{
                    var f=type.getDeclaredField("id");
                    f.setAccessible(true);
                    f.set(entity,value);
                    return entity;
                }
                catch(NoSuchFieldException e){
                    type=type.getSuperclass();
                }
            }
            throw new IllegalStateException("Identifiant absent");
        }
        catch(IllegalAccessException e){
            throw new IllegalStateException(e);
        }
    }
    public static <T> void echo(org.springframework.data.jpa.repository.JpaRepository<T,Long> repo) {
        when(repo.save(any())).thenAnswer(i->i.getArgument(0));
        when(repo.saveAndFlush(any())).thenAnswer(i->i.getArgument(0));
    }
    public static void sansEcriture(Object repo) {
        assertFalse(mockingDetails(repo).getInvocations().stream().anyMatch(i->i.getMethod().getName().startsWith("save")||i.getMethod().getName().startsWith("delete")),"Un refus ne doit pas écrire en base");
    }
    public static void avecEcriture(Object repo) {
        assertTrue(mockingDetails(repo).getInvocations().stream().anyMatch(i->i.getMethod().getName().startsWith("save")),"L’action doit être persistée");
    }
    public static Patient patient(){
        var p=id(new Patient(),10);
        p.setEmail(EMAIL);
        p.setNom("Exemple");
        p.setPrenom("Patient");
        p.setAdresseSoins("Adresse fictive");
        p.setCodePostal("1000");
        p.setRole(RoleUtilisateur.PATIENT);
        return p;
    }
    public static Profession profession(){
        var p=id(new Profession(),1);
        p.setLibelle("Profession fictive");
        return p;
    }
    public static Prestataire prestataire(){
        var p=id(new Prestataire(),10);
        p.setEmail(EMAIL);
        p.setNom("Exemple");
        p.setPrenom("Prestataire");
        p.setNumeroProfessionnel("FICTIF-1");
        p.setRole(RoleUtilisateur.PRESTATAIRE);
        p.setStatutCompte(StatutCompte.VALIDE);
        p.setProfession(profession());
        return p;
    }
    public static Administrateur admin(){
        var a=id(new Administrateur(),1);
        a.setEmail(EMAIL);
        a.setRole(RoleUtilisateur.ADMINISTRATEUR);
        return a;
    }
    public static TypeSoin soin(){
        var s=id(new TypeSoin(),1);
        s.setLibelle("Soin fictif");
        s.setDureeMinutes(30);
        s.setProfessions(new HashSet<>(Set.of(profession())));
        return s;
    }
    public static Prestation prestation(){
        var p=id(new Prestation(),1);
        p.setPatient(patient());
        p.setPrestataire(prestataire());
        p.setTypeSoin(soin());
        p.setDateHeure(LocalDateTime.now().plusDays(3));
        p.setDureeMinutes(30);
        p.setAdresse("Adresse fictive");
        p.setStatut(StatutPrestation.DEMANDEE);
        return p;
    }
}
