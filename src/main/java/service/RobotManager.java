package service;

import enumerations.EDeplacement;
import exceptions.DeplacementException;
import exceptions.ErreurExecutionException;
import interfaces.IRobot;

/** Contexte du pattern Strategy : délègue le déplacement au robot. */
public class RobotManager {
    private final IRobot robot;

    public RobotManager(IRobot robot) {
        if (robot == null) {
            throw new IllegalArgumentException("Un robot est obligatoire");
        }
        this.robot = robot;
    }

    public void deplacement(EDeplacement commande) throws DeplacementException {
        try {
            robot.getStrategieDeplacement().deplacer(robot, commande);
        } catch (DeplacementException e) {
            throw new ErreurExecutionException(
                    "Erreur pendant l'exécution de la commande " + commande, e);
        }
    }

}
