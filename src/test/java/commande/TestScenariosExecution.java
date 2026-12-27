package commande;

import enumerations.EDeplacement;
import enumerations.EDirection;
import enumerations.EModeDeplacement;
import exceptions.DeplacementException;
import exceptions.ErreurExecutionException;
import interfaces.IRobot;
import modele.Aspirateur;
import modele.Drone;
import modele.Perimetre;
import modele.Position3D;
import modele.Tondeuse;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

// Scénarios de non-régression au format BDD : étant donné / quand / alors //
public class TestScenariosExecution {

    private static final Perimetre PERIMETRE = new Perimetre(0, 5, 0, 5, 0, 3);

    // Tondeuse //

    @Test
    public void etantDonneUneTondeuseDansChaqueCoin_quandElleAvanceVersLExterieur_alorsElleEstRefuseeEtNeBougePas() {
        Object[][] coins = {
                {0, 0, EDirection.NORTH}, {0, 0, EDirection.WEST},
                {5, 0, EDirection.NORTH}, {5, 0, EDirection.EAST},
                {0, 5, EDirection.SOUTH}, {0, 5, EDirection.WEST},
                {5, 5, EDirection.SOUTH}, {5, 5, EDirection.EAST}
        };
        for (Object[] coin : coins) {
            int x = (Integer) coin[0];
            int y = (Integer) coin[1];
            Tondeuse tondeuse = new Tondeuse(5, 5, x, y, (EDirection) coin[2]);

            ErreurExecutionException erreur = executerEnEchec(tondeuse, sol("A"));

            assertEquals(1, erreur.getNumeroInstruction());
            assertPosition(tondeuse, x, y, (EDirection) coin[2]);
        }
    }

    @Test
    public void etantDonneUneTondeuseAuCentre_quandElleFaitLeTourDeLaGrille_alorsElleRevientAuDepart()
            throws DeplacementException {
        Tondeuse tondeuse = new Tondeuse(5, 5, 0, 0, EDirection.EAST);

        new ExecuteurInstructions<>(tondeuse).executer(sol("AAAAADAAAAADAAAAADAAAAAD"));

        assertPosition(tondeuse, 0, 0, EDirection.EAST);
    }

    @Test
    public void etantDonneUneTondeuseRapideAUneCaseDuBord_quandElleAvance_alorsElleEstRefusee() {
        Tondeuse tondeuse = new Tondeuse(5, 5, 4, 3, EDirection.EAST, EModeDeplacement.RAPIDE);

        executerEnEchec(tondeuse, sol("A"));

        assertPosition(tondeuse, 4, 3, EDirection.EAST);
    }

    @Test
    public void etantDonneUneTondeuseQuiChangeDeMode_quandElleAvance_alorsLaDistanceSuitLeMode()
            throws DeplacementException {
        Tondeuse tondeuse = new Tondeuse(5, 5, 0, 0, EDirection.EAST);
        ExecuteurInstructions<Tondeuse> executeur = new ExecuteurInstructions<>(tondeuse);

        executeur.executer(sol("A"));
        tondeuse.setModeDeplacement(EModeDeplacement.RAPIDE);
        executeur.executer(sol("A"));

        assertPosition(tondeuse, 3, 0, EDirection.EAST);
    }

    @Test
    public void etantDonneUnProgrammeQuiEchoueAuMilieu_quandIlEstExecute_alorsLesInstructionsPrecedentesRestentAppliquees() {
        Tondeuse tondeuse = new Tondeuse(5, 5, 3, 1, EDirection.NORTH);

        ErreurExecutionException erreur = executerEnEchec(tondeuse, sol("GAAAA"));

        assertEquals(5, erreur.getNumeroInstruction());
        assertPosition(tondeuse, 0, 1, EDirection.WEST);
    }

    // Aspirateur //

    @Test
    public void etantDonneUnAspirateurFaceAUnObstacle_quandIlAvance_alorsIlSArreteJusteAvant()
            throws DeplacementException {
        Aspirateur aspirateur = new Aspirateur(5, 5, 1, 1, EDirection.EAST);
        aspirateur.getGrille().ajouterObstacle(4, 1);

        new ExecuteurInstructions<>(aspirateur).executer(sol("A"));

        assertEquals(3, aspirateur.getCaseFinale().getX());
        assertEquals(1, aspirateur.getCaseFinale().getY());
    }

    @Test
    public void etantDonneUnAspirateurColleAUnObstacle_quandIlAvance_alorsIlNeBougePas()
            throws DeplacementException {
        Aspirateur aspirateur = new Aspirateur(5, 5, 1, 1, EDirection.SOUTH);
        aspirateur.getGrille().ajouterObstacle(1, 2);

        new ExecuteurInstructions<>(aspirateur).executer(sol("A"));

        assertEquals(1, aspirateur.getCaseFinale().getX());
        assertEquals(1, aspirateur.getCaseFinale().getY());
    }

    @Test
    public void etantDonneUnAspirateurEntoureDObstacles_quandIlContourneParLaDroite_alorsIlTrouveLaSortie()
            throws DeplacementException {
        Aspirateur aspirateur = new Aspirateur(5, 5, 0, 0, EDirection.EAST);
        aspirateur.getGrille().ajouterObstacle(3, 0);

        new ExecuteurInstructions<>(aspirateur).executer(sol("ADAGA"));

        assertEquals(5, aspirateur.getCaseFinale().getX());
        assertEquals(5, aspirateur.getCaseFinale().getY());
        assertEquals(EDirection.EAST, aspirateur.getSens());
    }

    // Drone //

    @Test
    public void etantDonneUnDroneEnVol_quandIlDepasseChaqueBorneDuPerimetre_alorsIlEstRefuseEtNeBougePas() {
        List<InstructionDrone> sorties = Arrays.asList(
                InstructionDrone.deplacerHorizontalement(-3, 0),
                InstructionDrone.deplacerHorizontalement(4, 0),
                InstructionDrone.deplacerHorizontalement(0, -3),
                InstructionDrone.deplacerHorizontalement(0, 4),
                InstructionDrone.monter(2),
                InstructionDrone.descendre(3));
        for (InstructionDrone sortie : sorties) {
            Drone drone = new Drone(new Position3D(2, 2, 2), PERIMETRE, EDirection.NORTH);

            ErreurExecutionException erreur = executerEnEchec(drone, Arrays.asList(sortie));

            assertEquals(sortie.toString(), erreur.getInstruction());
            assertEquals(new Position3D(2, 2, 2), drone.getPosition());
        }
    }

    @Test
    public void etantDonneUnDroneEnVol_quandIlVaExactementSurLesBornes_alorsIlEstAccepte()
            throws DeplacementException {
        Drone drone = new Drone(new Position3D(2, 2, 2), PERIMETRE, EDirection.NORTH);
        ExecuteurInstructions<Drone> executeur = new ExecuteurInstructions<>(drone);

        executeur.executer(Arrays.asList(InstructionDrone.allerA(5, 5, 3)));
        assertEquals(new Position3D(5, 5, 3), drone.getPosition());

        executeur.executer(Arrays.asList(InstructionDrone.allerA(0, 0, 1)));
        assertEquals(new Position3D(0, 0, 1), drone.getPosition());
    }

    @Test
    public void etantDonneUnPerimetreSansHauteur_quandLeDroneDecolle_alorsIlEstRefuse() {
        Drone drone = new Drone(new Position3D(1, 1, 0), new Perimetre(0, 5, 0, 5, 0, 0), EDirection.NORTH);

        ErreurExecutionException erreur = executerEnEchec(drone, Arrays.asList(InstructionDrone.decoller()));

        assertEquals("DECOLLER", erreur.getInstruction());
        assertFalse(drone.isEnVol());
    }

    @Test
    public void etantDonneUnDroneAuSol_quandIlSeDeplaceSansDecoller_alorsIlEstRefuse() {
        Drone drone = new Drone(new Position3D(1, 1, 0), PERIMETRE, EDirection.NORTH);

        executerEnEchec(drone, Arrays.asList(InstructionDrone.deplacerHorizontalement(1, 0)));
        executerEnEchec(drone, Arrays.asList(InstructionDrone.allerA(3, 3, 1)));
        executerEnEchec(drone, Arrays.asList(InstructionDrone.retourPointDeDepart()));

        assertEquals(new Position3D(1, 1, 0), drone.getPosition());
    }

    @Test
    public void etantDonneUneMissionQuiEchoueAuMilieu_quandElleEstExecutee_alorsLeDroneResteALaDerniereEtapeValide() {
        Drone drone = new Drone(new Position3D(1, 1, 0), PERIMETRE, EDirection.NORTH);

        ErreurExecutionException erreur = executerEnEchec(drone, Arrays.asList(
                InstructionDrone.decoller(),
                InstructionDrone.deplacerHorizontalement(1, 0),
                InstructionDrone.monter(9),
                InstructionDrone.atterrir()));

        assertEquals(3, erreur.getNumeroInstruction());
        assertEquals(new Position3D(2, 1, 1), drone.getPosition());
        assertTrue(drone.isEnVol());
    }

    private static <R> ErreurExecutionException executerEnEchec(R robot, List<? extends Instruction<?>> instructions) {
        try {
            new ExecuteurInstructions<>(robot).executer(instructions);
        } catch (ErreurExecutionException e) {
            return e;
        } catch (DeplacementException e) {
            fail("Une ErreurExecutionException est attendue, reçu : " + e);
        }
        fail("Le programme aurait dû échouer");
        return null;
    }

    private static List<Instruction<IRobot>> sol(String lettres) {
        List<Instruction<IRobot>> instructions = new ArrayList<>();
        for (char lettre : lettres.toCharArray()) {
            instructions.add(new InstructionDeplacementSol(EDeplacement.valueOf(String.valueOf(lettre))));
        }
        return instructions;
    }

    private static void assertPosition(IRobot robot, int x, int y, EDirection sens) {
        assertEquals(x, robot.getCaseFinale().getX());
        assertEquals(y, robot.getCaseFinale().getY());
        assertEquals(sens, robot.getSens());
    }
}
