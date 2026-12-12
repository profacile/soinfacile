package be.profacile.soinfacile.domain.exception;

public class AuthentificationException extends RuntimeException {
    public AuthentificationException() {
        super("Identifiants invalides");
    }
}
