package commande;

import exceptions.DeplacementException;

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

    // S'arrête à la première instruction refusée par le robot //
    public void executer(List<? extends Instruction<? super R>> instructions) throws DeplacementException {
        if (instructions == null) {
            throw new IllegalArgumentException("La liste d'instructions est obligatoire");
        }
        for (Instruction<? super R> instruction : instructions) {
            if (instruction == null) {
                throw new IllegalArgumentException("Une instruction est absente de la liste");
            }
            instruction.executer(robot);
        }
    }

    public R getRobot() {
        return robot;
    }
}
