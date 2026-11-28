package modele;

import enumerations.EDirection;
import interfaces.IRobot;
import strategie.DeplacementAspirateur;
import strategie.StrategieDeplacement;

/** aspirateur qui avance sans heurter les obstacles */
public class Aspirateur implements IRobot {
    private final Grille2D grille;
    private Case caseFinale;
    private EDirection sens;
    private final StrategieDeplacement strategieDeplacement;

    /** crée un aspirateur avec sa stratégie dédiée */
    public Aspirateur(int lignes, int colonnes, int posX, int posY, EDirection sens) {
        this.grille = new Grille2D(lignes, colonnes);
        this.caseFinale = grille.getCase(posX, posY);
        setSens(sens);
        this.strategieDeplacement = new DeplacementAspirateur();
    }

    @Override public EDirection getSens() { return sens; }

    @Override
    public void setSens(EDirection sens) {
        if (sens == null) {
            throw new IllegalArgumentException("L'orientation du robot ne peut pas être null");
        }
        this.sens = sens;
    }

    @Override public Case getCaseFinale() { return caseFinale; }

    @Override
    public void setCaseFinale(Case caseFinale) {
        if (caseFinale == null) {
            throw new IllegalArgumentException("La position du robot ne peut pas être null");
        }
        this.caseFinale = caseFinale;
    }

    @Override public Grille2D getGrille() { return grille; }
    @Override public StrategieDeplacement getStrategieDeplacement() { return strategieDeplacement; }

    @Override
    public String toString() {
        return "Ma position finale est X = " + caseFinale.getX()
                + ", Y = " + caseFinale.getY()
                + " et je suis orienté : " + sens;
    }
}
