package exceptions;

/** Signale des coordonnées qui ne désignent pas une position valide sur une grille. */
public class CoordonneesInvalidesException extends IndexOutOfBoundsException {
    private static final long serialVersionUID = 1L;

    public CoordonneesInvalidesException(String message) {
        super(message);
    }

    public CoordonneesInvalidesException(String message, Throwable cause) {
        super(message);
        initCause(cause);
    }
}
