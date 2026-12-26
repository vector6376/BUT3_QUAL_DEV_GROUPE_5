package strategie;

import enumerations.EDeplacement;
import enumerations.EDirection;
import exceptions.CoordonneesInvalidesException;
import exceptions.DeplacementException;
import interfaces.IRobot;
import modele.Case;

/** Avance sans heurter les obstacles ni le bord de la grille */
public class DeplacementAspirateur implements StrategieDeplacement {
    private final StrategieTondeuse rotations = new StrategieTondeuse();

    @Override
    public void deplacer(IRobot robot, EDeplacement commande) throws DeplacementException {
        if (robot == null || commande == null) {
            throw new IllegalArgumentException("Le robot et la commande sont obligatoires");
        }
        if (commande != EDeplacement.A) {
            rotations.deplacer(robot, commande);
            return;
        }
        avancerJusquaObstacle(robot);
    }

    private void avancerJusquaObstacle(IRobot robot) {
        EDirection direction = robot.getSens();
        if (direction == null) {
            throw new IllegalArgumentException("Orientation du robot absente");
        }

        int x = robot.getCaseFinale().getX();
        int y = robot.getCaseFinale().getY();
        while (true) {
            switch (direction) {
                case NORTH: y--; break;
                case EAST: x++; break;
                case SOUTH: y++; break;
                case WEST: x--; break;
                default: throw new IllegalArgumentException("Orientation inconnue");
            }

            final Case prochaineCase;
            try {
                prochaineCase = robot.getGrille().getCase(x, y);
            } catch (CoordonneesInvalidesException bordGrille) {
                return;
            } catch (IndexOutOfBoundsException bordGrille) {
                return;
            }
            if (prochaineCase.isObstacle()) {
                return;
            }
            robot.setCaseFinale(prochaineCase);
        }
    }
}
