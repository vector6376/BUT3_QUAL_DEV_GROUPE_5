package commande;

import exceptions.DeplacementException;
import exceptions.ErreurExecutionException;
import exceptions.IncompatibiliteRobotException;

import java.util.List;

// Exécute dans l'ordre les instructions d'un robot (pattern Command) //
public class ExecuteurInstructions<R> {

    private final R robot;

    public ExecuteurInstructions(R robot) {
        if (robot == null) {
            throw new IllegalArgumentException("Un robot est obligatoire");
        }
        this.robot = robot;
    }

    // Vérifie chaque instruction puis l'exécute //
    public void executer(List<? extends Instruction<?>> instructions) throws DeplacementException {
        if (instructions == null) {
            throw new IllegalArgumentException("La liste d'instructions est obligatoire");
        }
        int numero = 0;
        for (Instruction<?> instruction : instructions) {
            numero++;
            if (instruction == null) {
                throw new IllegalArgumentException("L'instruction n°" + numero + " est absente de la liste");
            }
            if (!instruction.accepte(robot)) {
                throw new IncompatibiliteRobotException("Instruction n°" + numero + " (" + instruction
                        + ") incompatible avec le robot " + robot.getClass().getSimpleName());
            }
            try {
                executerSurLeRobot(instruction);
            } catch (DeplacementException | RuntimeException e) {
                throw new ErreurExecutionException(numero, instruction.toString(), e);
            }
        }
    }

    // Le type a été vérifié par accepte() juste avant //
    @SuppressWarnings("unchecked")
    private void executerSurLeRobot(Instruction<?> instruction) throws DeplacementException {
        ((Instruction<Object>) instruction).executer(robot);
    }

    public R getRobot() {
        return robot;
    }
}
