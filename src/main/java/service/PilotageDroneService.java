package service;

import exceptions.DeplacementInvalideException;
import modele.Drone;
import modele.Position3D;

import java.util.ArrayList;
import java.util.List;

public class PilotageDroneService {

    private final Drone drone;

    public PilotageDroneService(Drone drone) {
        if (drone == null) {
            throw new IllegalArgumentException("Un drone est obligatoire");
        }
        this.drone = drone;
    }

    public void allerA(int x, int y, int z) throws DeplacementInvalideException {
        if (!drone.isEnVol()) {
            throw new DeplacementInvalideException("Le drone doit être en vol pour se déplacer");
        }

        Position3D cible = new Position3D(x, y, z);
        if (!drone.getPerimetre().contient(cible)) {
            throw new DeplacementInvalideException("La cible (" + x + ", " + y + ", " + z + ") est hors du périmètre autorisé");
        }

        List<Position3D> etapes = calculerTrajet(drone.getPosition(), cible);
        executerTrajet(etapes);
    }

    public List<Position3D> calculerTrajet(Position3D depart, Position3D cible) {
        List<Position3D> etapes = new ArrayList<>();
        int x = depart.getX();
        int y = depart.getY();
        int z = depart.getZ();

        if (cible.getZ() > 0) {
            while (x != cible.getX() && y != cible.getY() && z != cible.getZ()) {
                x += Integer.compare(cible.getX(), x);
                y += Integer.compare(cible.getY(), y);
                z += Integer.compare(cible.getZ(), z);
                etapes.add(new Position3D(x, y, z));
            }
        }

        while (x != cible.getX() && y != cible.getY()) {
            x += Integer.compare(cible.getX(), x);
            y += Integer.compare(cible.getY(), y);
            etapes.add(new Position3D(x, y, z));
        }

        while (x != cible.getX()) {
            x += Integer.compare(cible.getX(), x);
            etapes.add(new Position3D(x, y, z));
        }

        while (y != cible.getY()) {
            y += Integer.compare(cible.getY(), y);
            etapes.add(new Position3D(x, y, z));
        }

        while (z != cible.getZ()) {
            z += Integer.compare(cible.getZ(), z);
            etapes.add(new Position3D(x, y, z));
        }

        return etapes;
    }

    private void executerTrajet(List<Position3D> etapes) throws DeplacementInvalideException {
        for (Position3D etape : etapes) {
            if (!drone.getPerimetre().contient(etape)) {
                throw new DeplacementInvalideException("Étape intermédiaire hors du périmètre autorisé");
            }
            Position3D position = drone.getPosition();
            try {
                int deltaX = Math.subtractExact(etape.getX(), position.getX());
                int deltaY = Math.subtractExact(etape.getY(), position.getY());
                int deltaZ = Math.subtractExact(etape.getZ(), position.getZ());

                if (deltaX != 0 && deltaY != 0 && deltaZ != 0) {
                    drone.deplacerDiagonalement(deltaX, deltaY, deltaZ);
                } else if (deltaZ > 0) {
                    drone.monter(deltaZ);
                } else if (deltaZ < 0) {
                    drone.descendre(Math.negateExact(deltaZ));
                } else {
                    drone.deplacerHorizontalement(deltaX, deltaY);
                }
            } catch (ArithmeticException | IllegalArgumentException | IllegalStateException e) {
                throw new DeplacementInvalideException("Étape de déplacement impossible", e);
            }
            if (!etape.equals(drone.getPosition())) {
                throw new DeplacementInvalideException("Étape de déplacement refusée par le drone");
            }
        }
    }

    public void retourPointDeDepart() throws DeplacementInvalideException {
        if (!drone.isEnVol()) {
            throw new DeplacementInvalideException("Le drone est déjà au sol");
        }
        Position3D initiale = drone.getPositionInitiale();
        allerA(initiale.getX(), initiale.getY(), drone.getPosition().getZ());
        drone.atterrir();
    }
}
