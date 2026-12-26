package modele;

import enumerations.EDirection;
<<<<<<< HEAD
import exceptions.CoordonneesInvalidesException;
import exceptions.HorsPerimetreException;
=======
import strategie.StrategieDeplacementDrone;
>>>>>>> origin/main

/** Drone limité à un périmètre 3d */
public class Drone {
    private Position3D position;
    private final Position3D positionInitiale;
    private final Perimetre perimetre;
    private final StrategieDeplacementDrone strategieDeplacement;
    private EDirection sens;
    private boolean enVol;

    public Drone(Position3D positionInitiale, Perimetre perimetre, EDirection sens) {
        this(positionInitiale, perimetre, sens, new StrategieDeplacementDrone());
    }

    public Drone(Position3D positionInitiale, Perimetre perimetre, EDirection sens,
            StrategieDeplacementDrone strategieDeplacement) {
        if (positionInitiale == null || perimetre == null || sens == null || strategieDeplacement == null) {
            throw new IllegalArgumentException(
                    "La position, le périmètre, l'orientation et la stratégie sont obligatoires");
        }
        if (!perimetre.contient(positionInitiale)) {
            throw new HorsPerimetreException("La position initiale doit être dans le périmètre autorisé");
        }
        this.positionInitiale = positionInitiale;
        this.position = positionInitiale;
        this.perimetre = perimetre;
        this.strategieDeplacement = strategieDeplacement;
        this.sens = sens;
        this.enVol = positionInitiale.getZ() > 0;
    }

    public Position3D getPosition() {
        return position;
    }

    /** Change la position si elle reste dans le périmètre */
    public void setPosition(Position3D position) {
        if (position == null || !perimetre.contient(position)) {
            throw new HorsPerimetreException("La position doit être dans le périmètre autorisé");
        }
        this.position = position;
        this.enVol = position.getZ() > 0;
    }

    /** Décolle en montant une unité si le périmètre le permet */
    public void decoller() {
        if (enVol) {
            throw new IllegalStateException("Le drone est déjà en vol");
        }
        Position3D positionDecollage = new Position3D(position.getX(), position.getY(), position.getZ() + 1);
        if (!perimetre.contient(positionDecollage)) {
            throw new HorsPerimetreException("Le drone ne peut pas décoller dans ce périmètre");
        }
        setPosition(positionDecollage);
    }

    /** Atterrit sans changer les coordonnées x, y */
    public void atterrir() {
        if (!enVol) {
            throw new IllegalStateException("Le drone est déjà au sol");
        }
        Position3D positionAtterrissage = new Position3D(position.getX(), position.getY(), 0);
        if (!perimetre.contient(positionAtterrissage)) {
            throw new HorsPerimetreException("Le drone ne peut pas atterrir dans ce périmètre");
        }
        setPosition(positionAtterrissage);
    }

    /** Monte en vol si le périmètre le permet */
    public void monter(int distance) {
        deplacerZ(distance);
    }

    /** Descend en vol si le périmètre le permet */
    public void descendre(int distance) {
        deplacerZ(-distance);
    }

    /** Garde sa position pendant le vol */
    public void volStationnaire() {
        if (!enVol) {
            throw new IllegalStateException("Le drone doit être en vol pour rester en vol stationnaire");
        }
        // Position inchangée
    }

    private void deplacerZ(int delta) {
        if (!enVol) {
            return;
        }
        try {
            Position3D cible = new Position3D(position.getX(), position.getY(), Math.addExact(position.getZ(), delta));
            if (perimetre.contient(cible)) {
                setPosition(cible);
            }
        } catch (ArithmeticException e) {
            // Dépassement de la capacité des entiers
        }
    }

    /** Effectue un quart de tour vers la droite sans bouger */
    public void tourner() {
        switch (sens) {
            case NORTH:
                sens = EDirection.EAST;
                break;
            case EAST:
                sens = EDirection.SOUTH;
                break;
            case SOUTH:
                sens = EDirection.WEST;
                break;
            case WEST:
                sens = EDirection.NORTH;
                break;
            default:
                throw new IllegalStateException("Orientation du drone inconnue");
        }
    }

    /** Déplace le drone sur x et y sans changer z */
    public void deplacerHorizontalement(int deltaX, int deltaY) {
        strategieDeplacement.deplacerHorizontalement(this, deltaX, deltaY);
    }

<<<<<<< HEAD
        final Position3D destination;
        try {
            destination = new Position3D(
                    Math.addExact(position.getX(), deltaX),
                    Math.addExact(position.getY(), deltaY),
                    position.getZ());
        } catch (ArithmeticException e) {
            throw new CoordonneesInvalidesException(
                    "Le déplacement dépasse les coordonnées représentables.", e);
        }

        if (!perimetre.contient(destination)) {
            throw new HorsPerimetreException("Le déplacement sort du périmètre autorisé");
        }
        setPosition(destination);
=======
    /** Déplace le drone sur x y et z en même temps */
    public void deplacerDiagonalement(int deltaX, int deltaY, int deltaZ) {
        strategieDeplacement.deplacerDiagonalement(this, deltaX, deltaY, deltaZ);
>>>>>>> origin/main
    }

    public Position3D getPositionInitiale() {
        return positionInitiale;
    }

    public Perimetre getPerimetre() {
        return perimetre;
    }

    public StrategieDeplacementDrone getStrategieDeplacement() {
        return strategieDeplacement;
    }

    public EDirection getSens() {
        return sens;
    }

    public void setSens(EDirection sens) {
        if (sens == null) {
            throw new IllegalArgumentException("L'orientation est obligatoire");
        }
        this.sens = sens;
    }

    public boolean isEnVol() {
        return enVol;
    }
}
