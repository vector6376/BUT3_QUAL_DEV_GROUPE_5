package exceptions;

/** Signale des coordonnées qui ne désignent pas une position valide. */
public class CoordonneesInvalidesException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public CoordonneesInvalidesException(String message) {
        super(message);
    }

    public CoordonneesInvalidesException(String message, Throwable cause) {
        super(message, cause);
    }
}
