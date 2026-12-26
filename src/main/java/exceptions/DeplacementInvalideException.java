package exceptions;

<<<<<<< HEAD
/** Signale qu'un déplacement demandé ne respecte pas les règles du robot. */
public class DeplacementInvalideException extends DeplacementException {
=======
public class DeplacementInvalideException extends Exception {

>>>>>>> origin/main
    private static final long serialVersionUID = 1L;

    public DeplacementInvalideException(String message) {
        super(message);
    }

    public DeplacementInvalideException(String message, Throwable cause) {
        super(message, cause);
    }
}
