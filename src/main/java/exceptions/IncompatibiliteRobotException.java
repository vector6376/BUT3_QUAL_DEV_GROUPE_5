package exceptions;

/** Signale qu'une opération ou des paramètres ne correspondent pas au type de robot. */
public class IncompatibiliteRobotException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public IncompatibiliteRobotException(String message) {
        super(message);
    }
}
