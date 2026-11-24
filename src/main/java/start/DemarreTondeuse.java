package start;

import enumerations.EModeDeplacement;
import exceptions.DeplacementException;
import modele.Tondeuse;
import service.RobotManager;

import java.util.logging.Level;
import java.util.logging.Logger;

import static enumerations.EDeplacement.*;
import static enumerations.EDirection.*;

/** Démonstration de deux stratégies sur une même interface RobotManager. */
public class DemarreTondeuse {
    private static final Logger LOGGER = Logger.getLogger(DemarreTondeuse.class.getName());

    public static void main(String[] args) throws DeplacementException {
        Tondeuse standard = new Tondeuse(5, 5, 1, 2, NORTH);
        Tondeuse rapide = new Tondeuse(5, 5, 1, 2, NORTH, EModeDeplacement.RAPIDE);
        RobotManager managerStandard = new RobotManager(standard);
        RobotManager managerRapide = new RobotManager(rapide);

        managerStandard.deplacement(A);
        managerRapide.deplacement(A);
        LOGGER.log(Level.INFO, "Standard : {0}", standard);
        LOGGER.log(Level.INFO, "Rapide   : {0}", rapide);

        rapide.setModeDeplacement(EModeDeplacement.STANDARD);
        managerRapide.deplacement(D);
        managerRapide.deplacement(A);
        LOGGER.log(Level.INFO, "Rapide après changement de stratégie : {0}", rapide);
    }
}
