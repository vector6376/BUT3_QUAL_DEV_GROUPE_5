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

    public Position3D getPositionInitiale() {
        return positionInitiale;
    }

    public Perimetre getPerimetre() {
        return perimetre;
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
