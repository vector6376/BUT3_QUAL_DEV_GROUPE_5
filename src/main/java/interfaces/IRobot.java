package interfaces;

import enumerations.EDirection;
import modele.Case;
import modele.Grille2D;
import strategie.StrategieDeplacement;

/** contrat commun des robots pilotables */
public interface IRobot {
    EDirection getSens();
    void setSens(EDirection sens);
    Case getCaseFinale();
    void setCaseFinale(Case caseFinale);
    Grille2D getGrille();
    StrategieDeplacement getStrategieDeplacement();
}
