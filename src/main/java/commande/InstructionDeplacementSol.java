package commande;

import enumerations.EDeplacement;
import exceptions.DeplacementException;
import interfaces.IRobot;

public class InstructionDeplacementSol implements Instruction<IRobot> {

    private final EDeplacement commande;

    public InstructionDeplacementSol(EDeplacement commande) {
        if (commande == null) {
            throw new IllegalArgumentException("La commande est obligatoire");
        }
        this.commande = commande;
    }

    @Override
    public void executer(IRobot robot) throws DeplacementException {
        if (robot == null) {
            throw new IllegalArgumentException("Un robot est obligatoire");
        }
        robot.getStrategieDeplacement().deplacer(robot, commande);
    }

    @Override
    public boolean accepte(Object robot) {
        return robot instanceof IRobot;
    }

    public EDeplacement getCommande() {
        return commande;
    }

    @Override
    public String toString() {
        return commande.name();
    }
}
