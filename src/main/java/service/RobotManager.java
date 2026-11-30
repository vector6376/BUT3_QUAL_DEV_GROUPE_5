package service;

import enumerations.EDeplacement;
import exceptions.DeplacementException;
import interfaces.IRobot;

/** Délègue les déplacements à la stratégie du robot */
public class RobotManager {
    private final IRobot robot;

    public RobotManager(IRobot robot) {
        if (robot == null) {
            throw new IllegalArgumentException("Un robot est obligatoire");
        }
        this.robot = robot;
    }

    public void deplacement(EDeplacement commande) throws DeplacementException {
        robot.getStrategieDeplacement().deplacer(robot, commande);
    }

}
