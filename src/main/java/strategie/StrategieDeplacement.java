package strategie;

import enumerations.EDeplacement;
import exceptions.DeplacementException;
import interfaces.IRobot;

/** contrat de déplacement des robots */
public interface StrategieDeplacement {
    void deplacer(IRobot robot, EDeplacement commande) throws DeplacementException;
}
