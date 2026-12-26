package exceptions;

/** Signale qu'une position de drone est en dehors de son périmètre autorisé. */
public class HorsPerimetreException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public HorsPerimetreException(String message) {
        super(message);
    }

    public HorsPerimetreException(String message, Throwable cause) {
        super(message, cause);
    }
}
