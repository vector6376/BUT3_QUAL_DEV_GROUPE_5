package modele;

import enumerations.EDirection;

/** Modèle d'un drone évoluant dans un périmètre tridimensionnel. */
public class Drone {
    private Position3D position;
    private final Position3D positionInitiale;
    private final Perimetre perimetre;
    private EDirection sens;
    private boolean enVol;

    public Drone(Position3D positionInitiale, Perimetre perimetre, EDirection sens) {
        if (positionInitiale == null || perimetre == null || sens == null) {
            throw new IllegalArgumentException("La position, le périmètre et l'orientation sont obligatoires");
        }
        if (!perimetre.contient(positionInitiale)) {
            throw new IllegalArgumentException("La position initiale doit être dans le périmètre autorisé");
        }
        this.positionInitiale = positionInitiale;
        this.position = positionInitiale;
        this.perimetre = perimetre;
        this.sens = sens;
        this.enVol = positionInitiale.getZ() > 0;
    }

    public Position3D getPosition() {
        return position;
    }

    /** Met à jour la position si elle reste dans le périmètre autorisé. */
    public void setPosition(Position3D position) {
        if (position == null || !perimetre.contient(position)) {
            throw new IllegalArgumentException("La position doit être dans le périmètre autorisé");
        }
        this.position = position;
        this.enVol = position.getZ() > 0;
    }

    /** Fait monter le drone d'une unité, s'il est au sol et que la zone l'autorise. */
    public void decoller() {
        if (enVol) {
            throw new IllegalStateException("Le drone est déjà en vol");
        }
        Position3D positionDecollage = new Position3D(position.getX(), position.getY(), position.getZ() + 1);
        if (!perimetre.contient(positionDecollage)) {
            throw new IllegalStateException("Le drone ne peut pas décoller dans ce périmètre");
        }
        setPosition(positionDecollage);
    }

    /** Ramène le drone au sol à ses coordonnées X et Y actuelles. */
    public void atterrir() {
        if (!enVol) {
            throw new IllegalStateException("Le drone est déjà au sol");
        }
        Position3D positionAtterrissage = new Position3D(position.getX(), position.getY(), 0);
        if (!perimetre.contient(positionAtterrissage)) {
            throw new IllegalStateException("Le drone ne peut pas atterrir dans ce périmètre");
        }
        setPosition(positionAtterrissage);
    }

    /** Fait monter le drone de la distance donnée ; déplacement ignoré hors périmètre ou au sol. */
    public void monter(int distance) {
        deplacerZ(distance);
    }

    /** Fait descendre le drone de la distance donnée ; déplacement ignoré hors périmètre ou au sol. */
    public void descendre(int distance) {
        deplacerZ(-distance);
    }

    /** Le drone reste en vol stationnaire : sa position ne change pas. */
    public void volStationnaire() {
        // Aucun changement de position : le drone fait du surplace.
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
            // Une altitude hors des entiers représentables est également hors périmètre.
        }
    }

    /** Tourne le drone d'un quart de tour vers la droite sans déplacer sa position. */
    public void tourner() {
        switch (sens) {
            case NORTH: sens = EDirection.EAST; break;
            case EAST: sens = EDirection.SOUTH; break;
            case SOUTH: sens = EDirection.WEST; break;
            case WEST: sens = EDirection.NORTH; break;
            default: throw new IllegalStateException("Orientation du drone inconnue");
        }
    }

    /** Déplace le drone horizontalement, en conservant son altitude actuelle. */
    public void deplacerHorizontalement(int deltaX, int deltaY) {
        if (!enVol) {
            throw new IllegalStateException("Le drone doit être en vol pour se déplacer horizontalement");
        }
        final Position3D destination;
        try {
            destination = new Position3D(Math.addExact(position.getX(), deltaX),
                    Math.addExact(position.getY(), deltaY), position.getZ());
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Le déplacement dépasse les coordonnées représentables", e);
        }
        if (!perimetre.contient(destination)) {
            throw new IllegalArgumentException("Le déplacement sort du périmètre autorisé");
        }
        setPosition(destination);
    }

    public Position3D getPositionInitiale() { return positionInitiale; }
    public Perimetre getPerimetre() { return perimetre; }
    public EDirection getSens() { return sens; }

    public void setSens(EDirection sens) {
        if (sens == null) {
            throw new IllegalArgumentException("L'orientation est obligatoire");
        }
        this.sens = sens;
    }

    public boolean isEnVol() { return enVol; }
}
