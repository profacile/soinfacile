package be.profacile.soinfacile.domain.security;

public interface VerificationMotDePasse {
    boolean verifier(String saisie, String hash);
}
