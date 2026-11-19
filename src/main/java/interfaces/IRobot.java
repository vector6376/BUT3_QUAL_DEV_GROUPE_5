package interfaces;

import enumerations.EDirection;
import modele.Case;
import modele.Grille2D;
import strategie.StrategieDeplacement;

/** Interface permettant de piloter le robot sans connaître son type concret. */
public interface IRobot {
    EDirection getSens();
    void setSens(EDirection sens);
    Case getCaseFinale();
    void setCaseFinale(Case caseFinale);
    Grille2D getGrille();
    StrategieDeplacement getStrategieDeplacement();
}
