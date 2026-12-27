package strategie;

import exceptions.CoordonneesInvalidesException;
import exceptions.HorsPerimetreException;
import modele.Drone;
import modele.Position3D;

/** stratégies de déplacement du drone */
public class StrategieDeplacementDrone {

    /** déplace le drone sur x et y sans changer z */
    public void deplacerHorizontalement(Drone drone, int deltaX, int deltaY) {
        deplacer(drone, deltaX, deltaY, 0);
    }

    /** déplace le drone sur x y et z en même temps */
    public void deplacerDiagonalement(Drone drone, int deltaX, int deltaY, int deltaZ) {
        if (deltaX == 0 || deltaY == 0 || deltaZ == 0) {
            throw new IllegalArgumentException("Un déplacement diagonal doit modifier x y et z");
        }
        deplacer(drone, deltaX, deltaY, deltaZ);
    }

    private void deplacer(Drone drone, int deltaX, int deltaY, int deltaZ) {
        if (drone == null) {
            throw new IllegalArgumentException("Un drone est obligatoire");
        }
        if (!drone.isEnVol()) {
            throw new IllegalStateException("Le drone doit être en vol pour se déplacer horizontalement");
        }

        Position3D position = drone.getPosition();
        final Position3D destination;
        try {
            destination = new Position3D(Math.addExact(position.getX(), deltaX),
                    Math.addExact(position.getY(), deltaY), Math.addExact(position.getZ(), deltaZ));
        } catch (ArithmeticException e) {
            throw new CoordonneesInvalidesException(
                    "Le déplacement dépasse les coordonnées représentables.", e);
        }
        if (!drone.getPerimetre().contient(destination)) {
            throw new HorsPerimetreException("Le déplacement sort du périmètre autorisé");
        }
        drone.setPosition(destination);
    }
}
