package parseur;

import enumerations.EDirection;
import enumerations.EModeDeplacement;
import exceptions.FormatFichierException;
import modele.Perimetre;
import modele.Position3D;

import java.util.Locale;

public class ParseurEnTete {

    public static final class EnTeteRobot {
        private final String type;
        private final int maxX;
        private final int maxY;
        private final EModeDeplacement mode;
        private final Perimetre perimetre;

        private EnTeteRobot(String type, int maxX, int maxY, EModeDeplacement mode, Perimetre perimetre) {
            this.type = type;
            this.maxX = maxX;
            this.maxY = maxY;
            this.mode = mode;
            this.perimetre = perimetre;
        }

        public String getType() {
            return type;
        }

        public int getMaxX() {
            return maxX;
        }

        public int getMaxY() {
            return maxY;
        }

        public EModeDeplacement getMode() {
            return mode;
        }

        public Perimetre getPerimetre() {
            return perimetre;
        }

        public boolean estDrone() {
            return "DRONE".equals(type);
        }
    }

    public static final class PositionInitiale {
        private final Position3D position;
        private final EDirection orientation;

        private PositionInitiale(Position3D position, EDirection orientation) {
            this.position = position;
            this.orientation = orientation;
        }

        public Position3D getPosition() {
            return position;
        }

        public EDirection getOrientation() {
            return orientation;
        }
    }

    public EnTeteRobot parserEnTete(String ligne, int numeroLigne) throws FormatFichierException {
        String[] tokens = decouper(ligne);
        if (tokens.length == 0) {
            throw new FormatFichierException("Ligne " + numeroLigne + " : en-tête de robot vide.");
        }
        String type = tokens[0].toUpperCase(Locale.ROOT);
        switch (type) {
            case "TONDEUSE":
                return parserEnTeteTondeuse(tokens, numeroLigne);
            case "ASPIRATEUR":
                return parserEnTeteAspirateur(tokens, numeroLigne);
            case "DRONE":
                return parserEnTeteDrone(tokens, numeroLigne);
            default:
                throw new FormatFichierException(
                        "Ligne " + numeroLigne + " : type de robot inconnu '" + tokens[0]
                                + "'. Types acceptés : TONDEUSE, ASPIRATEUR, DRONE.");
        }
    }

    private EnTeteRobot parserEnTeteTondeuse(String[] tokens, int numeroLigne) throws FormatFichierException {
        if (tokens.length < 3 || tokens.length > 4) {
            throw new FormatFichierException(
                    "Ligne " + numeroLigne + " : format attendu 'TONDEUSE maxX maxY [STANDARD|RAPIDE]'.");
        }
        int maxX = parserEntierPositifOuNul(tokens[1], numeroLigne, "maxX");
        int maxY = parserEntierPositifOuNul(tokens[2], numeroLigne, "maxY");
        EModeDeplacement mode = EModeDeplacement.STANDARD;
        if (tokens.length == 4) {
            try {
                mode = EModeDeplacement.valueOf(tokens[3].toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                throw new FormatFichierException(
                        "Ligne " + numeroLigne + " : mode invalide '" + tokens[3]
                                + "'. Modes acceptés : STANDARD, RAPIDE.", e);
            }
        }
        return new EnTeteRobot("TONDEUSE", maxX, maxY, mode, null);
    }

    private EnTeteRobot parserEnTeteAspirateur(String[] tokens, int numeroLigne) throws FormatFichierException {
        if (tokens.length != 3) {
            throw new FormatFichierException(
                    "Ligne " + numeroLigne + " : format attendu 'ASPIRATEUR maxX maxY'.");
        }
        int maxX = parserEntierPositifOuNul(tokens[1], numeroLigne, "maxX");
        int maxY = parserEntierPositifOuNul(tokens[2], numeroLigne, "maxY");
        return new EnTeteRobot("ASPIRATEUR", maxX, maxY, null, null);
    }

    private EnTeteRobot parserEnTeteDrone(String[] tokens, int numeroLigne) throws FormatFichierException {
        if (tokens.length != 7) {
            throw new FormatFichierException(
                    "Ligne " + numeroLigne + " : format attendu 'DRONE minX maxX minY maxY minZ maxZ'.");
        }
        int minX = parserEntier(tokens[1], numeroLigne, "minX");
        int maxX = parserEntier(tokens[2], numeroLigne, "maxX");
        int minY = parserEntier(tokens[3], numeroLigne, "minY");
        int maxY = parserEntier(tokens[4], numeroLigne, "maxY");
        int minZ = parserEntier(tokens[5], numeroLigne, "minZ");
        int maxZ = parserEntier(tokens[6], numeroLigne, "maxZ");
        if (minX > maxX || minY > maxY || minZ > maxZ) {
            throw new FormatFichierException(
                    "Ligne " + numeroLigne + " : bornes de périmètre incohérentes (min > max).");
        }
        if (minZ < 0) {
            throw new FormatFichierException(
                    "Ligne " + numeroLigne + " : minZ doit être positif ou nul.");
        }
        return new EnTeteRobot("DRONE", 0, 0, null, new Perimetre(minX, maxX, minY, maxY, minZ, maxZ));
    }

    public PositionInitiale parserPosition(String ligne, boolean estDrone, int numeroLigne)
            throws FormatFichierException {
        String[] tokens = decouper(ligne);
        if (estDrone) {
            if (tokens.length != 4) {
                throw new FormatFichierException(
                        "Ligne " + numeroLigne + " : position de drone attendue 'x y z O'.");
            }
            int x = parserEntier(tokens[0], numeroLigne, "x");
            int y = parserEntier(tokens[1], numeroLigne, "y");
            int z = parserEntier(tokens[2], numeroLigne, "z");
            EDirection orientation = parserOrientation(tokens[3], numeroLigne);
            return new PositionInitiale(new Position3D(x, y, z), orientation);
        }
        if (tokens.length != 3) {
            throw new FormatFichierException(
                    "Ligne " + numeroLigne + " : position de robot au sol attendue 'x y O'.");
        }
        int x = parserEntier(tokens[0], numeroLigne, "x");
        int y = parserEntier(tokens[1], numeroLigne, "y");
        EDirection orientation = parserOrientation(tokens[2], numeroLigne);
        return new PositionInitiale(new Position3D(x, y, 0), orientation);
    }

    public EDirection parserOrientation(String code, int numeroLigne) throws FormatFichierException {
        switch (code.toUpperCase(Locale.ROOT)) {
            case "N":
                return EDirection.NORTH;
            case "E":
                return EDirection.EAST;
            case "W":
                return EDirection.WEST;
            case "S":
                return EDirection.SOUTH;
            default:
                throw new FormatFichierException(
                        "Ligne " + numeroLigne + " : orientation inconnue '" + code
                                + "'. Valeurs acceptées : N, E, W, S.");
        }
    }

    public int parserEntier(String valeur, int numeroLigne, String nomChamp) throws FormatFichierException {
        try {
            return Integer.parseInt(valeur);
        } catch (NumberFormatException e) {
            throw new FormatFichierException(
                    "Ligne " + numeroLigne + " : paramètre entier invalide pour " + nomChamp + " : '" + valeur + "'.",
                    e);
        }
    }

    private int parserEntierPositifOuNul(String valeur, int numeroLigne, String nomChamp)
            throws FormatFichierException {
        int entier = parserEntier(valeur, numeroLigne, nomChamp);
        if (entier < 0) {
            throw new FormatFichierException(
                    "Ligne " + numeroLigne + " : " + nomChamp + " doit être positif ou nul.");
        }
        return entier;
    }

    public String[] decouper(String ligne) {
        String net = ligne.trim();
        if (net.isEmpty()) {
            return new String[0];
        }
        return net.split("\\s+");
    }
}
