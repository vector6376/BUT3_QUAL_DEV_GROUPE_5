package factory;

import java.util.Locale;

import enumerations.EDirection;
import exceptions.IncompatibiliteRobotException;
import interfaces.IRobot;
import modele.Aspirateur;
import modele.Drone;
import modele.Perimetre;
import modele.Position3D;
import modele.Tondeuse;

/** Fabrique les robots à partir du type demandé. */
public final class RobotFactory {
    private static final String TYPES_DISPONIBLES = "TONDEUSE, ASPIRATEUR, DRONE";

    private RobotFactory() {
        // Classe utilitaire : toutes les créations passent par ses méthodes statiques.
    }

    /**
     * Crée un robot au sol à partir de ses dimensions de grille et de sa position.
     * La tondeuse est créée en mode standard.
     *
     * @throws IllegalArgumentException si le type est inconnu ou désigne un drone
     */
    public static IRobot creerRobot(String type, int lignes, int colonnes,
                                    int posX, int posY, EDirection sens) {
        switch (typeRobot(type)) {
            case TONDEUSE:
                return new Tondeuse(lignes, colonnes, posX, posY, sens);
            case ASPIRATEUR:
                return new Aspirateur(lignes, colonnes, posX, posY, sens);
            case DRONE:
                throw new IncompatibiliteRobotException(
                        "Le type DRONE nécessite une position 3D et un périmètre.");
            default:
                throw new IllegalStateException("Type de robot non pris en charge.");
        }
    }

    /** Crée un drone à partir de sa position initiale et de son périmètre. */
    public static Drone creerRobot(String type, Position3D positionInitiale,
                                   Perimetre perimetre, EDirection sens) {
        if (typeRobot(type) != TypeRobot.DRONE) {
            throw new IncompatibiliteRobotException(
                    "Le type " + type.trim().toUpperCase(Locale.ROOT)
                            + " nécessite les dimensions d'une grille 2D.");
        }
        return new Drone(positionInitiale, perimetre, sens);
    }

    private static TypeRobot typeRobot(String type) {
        if (type != null) {
            try {
                return TypeRobot.valueOf(type.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                // Le message commun ci-dessous indique les types acceptés.
            }
        }
        throw new IllegalArgumentException(
                "Type de robot inconnu : " + type + ". Types acceptés : " + TYPES_DISPONIBLES + ".");
    }

    private enum TypeRobot {
        TONDEUSE,
        ASPIRATEUR,
        DRONE
    }
}
