package parseur;

import commande.Instruction;
import enumerations.EDirection;
import enumerations.EModeDeplacement;
import modele.Perimetre;
import modele.Position3D;

import java.util.Collections;
import java.util.List;

public final class ProgrammeRobot {

    private final String type;
    private final int maxX;
    private final int maxY;
    private final EModeDeplacement mode;
    private final Perimetre perimetre;
    private final Position3D positionInitiale;
    private final EDirection orientation;
    private final List<Instruction<?>> instructions;

    private ProgrammeRobot(String type, int maxX, int maxY, EModeDeplacement mode,
                           Perimetre perimetre, Position3D positionInitiale,
                           EDirection orientation, List<Instruction<?>> instructions) {
        this.type = type;
        this.maxX = maxX;
        this.maxY = maxY;
        this.mode = mode;
        this.perimetre = perimetre;
        this.positionInitiale = positionInitiale;
        this.orientation = orientation;
        this.instructions = Collections.unmodifiableList(instructions);
    }

    public static ProgrammeRobot robotSol(String type, int maxX, int maxY, EModeDeplacement mode,
                                          int posX, int posY, EDirection orientation,
                                          List<Instruction<?>> instructions) {
        return new ProgrammeRobot(type, maxX, maxY, mode, null,
                new Position3D(posX, posY, 0), orientation, instructions);
    }

    public static ProgrammeRobot drone(Perimetre perimetre, Position3D positionInitiale,
                                       EDirection orientation, List<Instruction<?>> instructions) {
        return new ProgrammeRobot("DRONE", 0, 0, null, perimetre,
                positionInitiale, orientation, instructions);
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

    public Position3D getPositionInitiale() {
        return positionInitiale;
    }

    public EDirection getOrientation() {
        return orientation;
    }

    public List<Instruction<?>> getInstructions() {
        return instructions;
    }
}
