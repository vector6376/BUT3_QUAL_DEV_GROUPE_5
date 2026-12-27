package commande;

import exceptions.DeplacementException;
import exceptions.DeplacementInvalideException;
import modele.Drone;
import service.PilotageDroneService;

// Instruction d'un drone //
public final class InstructionDrone implements Instruction<Drone> {

    @FunctionalInterface
    private interface Action {
        void appliquer(Drone drone) throws DeplacementInvalideException;
    }

    private final String libelle;
    private final Action action;

    private InstructionDrone(String libelle, Action action) {
        this.libelle = libelle;
        this.action = action;
    }

    public static InstructionDrone decoller() {
        return new InstructionDrone("DECOLLER", Drone::decoller);
    }

    public static InstructionDrone atterrir() {
        return new InstructionDrone("ATTERRIR", Drone::atterrir);
    }

    public static InstructionDrone monter(int distance) {
        return new InstructionDrone("MONTER " + distance, drone -> drone.monter(distance));
    }

    public static InstructionDrone descendre(int distance) {
        return new InstructionDrone("DESCENDRE " + distance, drone -> drone.descendre(distance));
    }

    public static InstructionDrone tourner() {
        return new InstructionDrone("TOURNER", Drone::tourner);
    }

    public static InstructionDrone volStationnaire() {
        return new InstructionDrone("STATIONNAIRE", Drone::volStationnaire);
    }

    public static InstructionDrone deplacerHorizontalement(int deltaX, int deltaY) {
        return new InstructionDrone("HORIZONTAL " + deltaX + " " + deltaY,
                drone -> drone.deplacerHorizontalement(deltaX, deltaY));
    }

    public static InstructionDrone deplacerDiagonalement(int deltaX, int deltaY, int deltaZ) {
        return new InstructionDrone("DIAGONAL " + deltaX + " " + deltaY + " " + deltaZ,
                drone -> drone.deplacerDiagonalement(deltaX, deltaY, deltaZ));
    }

    public static InstructionDrone allerA(int x, int y, int z) {
        return new InstructionDrone("ALLER " + x + " " + y + " " + z,
                drone -> new PilotageDroneService(drone).allerA(x, y, z));
    }

    public static InstructionDrone retourPointDeDepart() {
        return new InstructionDrone("RETOUR", drone -> new PilotageDroneService(drone).retourPointDeDepart());
    }

    // Exécute l'action et ramène les refus du drone à une DeplacementException //
    @Override
    public void executer(Drone drone) throws DeplacementException {
        if (drone == null) {
            throw new IllegalArgumentException("Un drone est obligatoire");
        }
        try {
            action.appliquer(drone);
        } catch (DeplacementInvalideException | IllegalStateException | IllegalArgumentException e) {
            DeplacementException erreur = new DeplacementException(e.getMessage());
            erreur.initCause(e);
            throw erreur;
        }
    }

    @Override
    public String toString() {
        return libelle;
    }
}
