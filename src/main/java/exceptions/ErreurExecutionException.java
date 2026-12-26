package exceptions;

/** Enveloppe une erreur survenue pendant l'exécution d'une commande. */
public class ErreurExecutionException extends DeplacementException {
    private static final long serialVersionUID = 1L;

    private final int numeroInstruction;
    private final String instruction;

    public ErreurExecutionException(String message, Throwable cause) {
        this(message, -1, null, cause);
    }

    public ErreurExecutionException(int numeroInstruction, String instruction, Throwable cause) {
        this("Erreur pendant l'exécution de l'instruction " + numeroInstruction
                + " (" + instruction + ")", numeroInstruction, instruction, cause);
    }

    private ErreurExecutionException(String message, int numeroInstruction,
                                     String instruction, Throwable cause) {
        super(message, cause);
        this.numeroInstruction = numeroInstruction;
        this.instruction = instruction;
    }

    /** Renvoie -1 quand le numéro d'instruction n'est pas disponible. */
    public int getNumeroInstruction() {
        return numeroInstruction;
    }

    public String getInstruction() {
        return instruction;
    }
}
