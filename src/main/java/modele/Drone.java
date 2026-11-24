package modele;

import enumerations.EDirection;

public class Drone {
    private Position3D position;
    private final Position3D positionInitiale;
    private final Perimetre perimetre;
    private EDirection sens;
    private boolean enVol;

    public Drone(Position3D positionInitiale, Perimetre perimetre, EDirection sens) {
        if (positionInitiale == null || perimetre == null || sens == null) {
            throw new IllegalArgumentException("Paramètres obligatoires");
        }
        if (!perimetre.contient(positionInitiale)) {
            throw new IllegalArgumentException("Position initiale hors périmètre");
        }
        this.positionInitiale = positionInitiale;
        this.position = positionInitiale;
        this.perimetre = perimetre;
        this.sens = sens;
        this.enVol = positionInitiale.getZ() > 0;
    }

    public void decoller() {
        if (!enVol) {
            this.position = new Position3D(position.getX(), position.getY(), 1);
            this.enVol = true;
        }
    }

    public void atterrir() {
        this.position = new Position3D(position.getX(), position.getY(), 0);
        this.enVol = false;
    }

    public Position3D getPosition() { return position; }
    public void setPosition(Position3D position) { this.position = position; }
    public Position3D getPositionInitiale() { return positionInitiale; }
    public Perimetre getPerimetre() { return perimetre; }
    public EDirection getSens() { return sens; }
    public void setSens(EDirection sens) { this.sens = sens; }
    public boolean isEnVol() { return enVol; }
}