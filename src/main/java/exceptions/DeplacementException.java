package exceptions;

public class DeplacementException extends Exception {

	private static final long serialVersionUID = 1L;

	public DeplacementException(String message) {
		super(message);
	}

	public DeplacementException(String message, Throwable cause) {
		super(message, cause);
	}
}
