package start;

import commande.ExecuteurInstructions;
import dao.LecteurFichier;
import exceptions.DeplacementException;
import exceptions.FormatFichierException;
import exceptions.LectureFichierException;
import factory.RobotFactory;
import interfaces.IRobot;
import modele.Drone;
import modele.Position3D;
import modele.Tondeuse;
import parseur.InterpreteurFichier;
import parseur.ProgrammeRobot;

import java.io.PrintStream;
import java.util.List;

public class LancerProgramme {

    public static void main(String[] args) {
        String chemin = args.length > 0 ? args[0] : LecteurFichier.CHEMIN_PAR_DEFAUT;
        int resultat = lancer(chemin, System.out, System.err);
        if (resultat != 0) {
            System.exit(resultat);
        }
    }

    static int lancer(String chemin, PrintStream sortie, PrintStream erreurs) {
        try {
            List<String> lignes = new LecteurFichier().lireLignes(chemin);
            List<ProgrammeRobot> programmes = new InterpreteurFichier().interpreter(lignes);
            for (ProgrammeRobot programme : programmes) {
                sortie.println(executer(programme));
            }
            return 0;
        } catch (LectureFichierException | FormatFichierException | DeplacementException
                 | IllegalArgumentException | IllegalStateException e) {
            erreurs.println(e.getMessage());
            return 1;
        }
    }

    private static String executer(ProgrammeRobot programme) throws DeplacementException {
        Position3D position = programme.getPositionInitiale();
        if ("DRONE".equals(programme.getType())) {
            Drone drone = RobotFactory.creerRobot(programme.getType(), position,
                    programme.getPerimetre(), programme.getOrientation());
            new ExecuteurInstructions<>(drone).executer(programme.getInstructions());
            Position3D finale = drone.getPosition();
            return "DRONE x=" + finale.getX() + " y=" + finale.getY() + " z=" + finale.getZ()
                    + " orientation=" + drone.getSens();
        }
        IRobot robot = RobotFactory.creerRobot(programme.getType(), programme.getMaxX(), programme.getMaxY(),
                position.getX(), position.getY(), programme.getOrientation());
        if (robot instanceof Tondeuse && programme.getMode() != null) {
            ((Tondeuse) robot).setModeDeplacement(programme.getMode());
        }
        new ExecuteurInstructions<>(robot).executer(programme.getInstructions());
        return programme.getType() + " " + robot;
    }
}
