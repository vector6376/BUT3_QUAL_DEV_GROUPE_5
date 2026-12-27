package parseur;

import commande.Instruction;
import enumerations.EDirection;
import enumerations.EModeDeplacement;
import exceptions.FormatFichierException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InterpreteurFichier {

    private final ParseurEnTete parseurEnTete;
    private final ParseurInstructions parseurInstructions;

    public InterpreteurFichier() {
        this(new ParseurEnTete(), new ParseurInstructions());
    }

    public InterpreteurFichier(ParseurEnTete parseurEnTete, ParseurInstructions parseurInstructions) {
        this.parseurEnTete = parseurEnTete;
        this.parseurInstructions = parseurInstructions;
    }

    public List<ProgrammeRobot> interpreter(List<String> lignes) throws FormatFichierException {
        if (lignes == null || lignes.isEmpty()) {
            throw new FormatFichierException("Le fichier de paramétrage est vide.");
        }
        List<LigneNumerotee> utiles = filtrerLignesUtiles(lignes);
        if (utiles.isEmpty()) {
            throw new FormatFichierException("Le fichier de paramétrage ne contient aucune instruction.");
        }
        String premierToken = parseurEnTete.decouper(utiles.get(0).texte)[0];
        if (estEntier(premierToken)) {
            return interpreterAncienFormat(utiles);
        }
        return interpreterNouveauFormat(utiles);
    }

    private List<ProgrammeRobot> interpreterAncienFormat(List<LigneNumerotee> utiles)
            throws FormatFichierException {
        StringBuilder concat = new StringBuilder();
        for (LigneNumerotee ligne : utiles) {
            if (concat.length() > 0) {
                concat.append(' ');
            }
            concat.append(ligne.texte.trim());
        }
        String[] tokens = parseurEnTete.decouper(concat.toString());
        if (tokens.length < 6) {
            throw new FormatFichierException(
                    "Ligne " + utiles.get(0).numero + " : format historique incomplet (attendu : maxX maxY x y O instructions).");
        }
        int numeroBase = utiles.get(0).numero;
        int maxX = parseurEnTete.parserEntier(tokens[0], numeroBase, "maxX");
        int maxY = parseurEnTete.parserEntier(tokens[1], numeroBase, "maxY");
        List<ProgrammeRobot> programmes = new ArrayList<>();
        int i = 2;
        while (i < tokens.length) {
            if (i + 3 >= tokens.length) {
                throw new FormatFichierException(
                        "Ligne " + numeroBase + " : définition de tondeuse incomplète.");
            }
            int x = parseurEnTete.parserEntier(tokens[i], numeroBase, "x");
            int y = parseurEnTete.parserEntier(tokens[i + 1], numeroBase, "y");
            EDirection orientation = parseurEnTete.parserOrientation(tokens[i + 2], numeroBase);
            List<Instruction<?>> instructions = parseurInstructions.parserSequenceSol(
                    tokens[i + 3], "TONDEUSE", numeroBase);
            programmes.add(ProgrammeRobot.robotSol(
                    "TONDEUSE", maxX, maxY, EModeDeplacement.STANDARD, x, y, orientation, instructions));
            i += 4;
        }
        return programmes;
    }

    private List<ProgrammeRobot> interpreterNouveauFormat(List<LigneNumerotee> utiles)
            throws FormatFichierException {
        List<ProgrammeRobot> programmes = new ArrayList<>();
        int index = 0;
        while (index < utiles.size()) {
            LigneNumerotee ligneEnTete = utiles.get(index++);
            ParseurEnTete.EnTeteRobot enTete = parseurEnTete.parserEnTete(ligneEnTete.texte, ligneEnTete.numero);
            if (index >= utiles.size()) {
                throw new FormatFichierException(
                        "Ligne " + ligneEnTete.numero + " : position initiale manquante pour " + enTete.getType() + ".");
            }
            LigneNumerotee lignePosition = utiles.get(index++);
            ParseurEnTete.PositionInitiale position = parseurEnTete.parserPosition(
                    lignePosition.texte, enTete.estDrone(), lignePosition.numero);

            if (enTete.estDrone()) {
                List<Instruction<?>> instructions = new ArrayList<>();
                while (index < utiles.size() && !estDebutBloc(utiles.get(index).texte)) {
                    LigneNumerotee ligneInstr = utiles.get(index++);
                    instructions.add(parseurInstructions.parserInstructionDrone(
                            ligneInstr.texte, ligneInstr.numero));
                }
                if (instructions.isEmpty()) {
                    throw new FormatFichierException(
                            "Ligne " + ligneEnTete.numero + " : aucune instruction fournie pour DRONE.");
                }
                programmes.add(ProgrammeRobot.drone(
                        enTete.getPerimetre(), position.getPosition(), position.getOrientation(), instructions));
            } else {
                if (index >= utiles.size() || estDebutBloc(utiles.get(index).texte)) {
                    throw new FormatFichierException(
                            "Ligne " + ligneEnTete.numero + " : instructions manquantes pour " + enTete.getType() + ".");
                }
                LigneNumerotee ligneInstr = utiles.get(index++);
                List<Instruction<?>> instructions = parseurInstructions.parserSequenceSol(
                        ligneInstr.texte, enTete.getType(), ligneInstr.numero);
                programmes.add(ProgrammeRobot.robotSol(
                        enTete.getType(), enTete.getMaxX(), enTete.getMaxY(), enTete.getMode(),
                        position.getPosition().getX(), position.getPosition().getY(),
                        position.getOrientation(), instructions));
            }
        }
        return programmes;
    }

    private List<LigneNumerotee> filtrerLignesUtiles(List<String> lignes) {
        List<LigneNumerotee> utiles = new ArrayList<>();
        for (int i = 0; i < lignes.size(); i++) {
            String ligne = lignes.get(i);
            if (ligne == null) {
                continue;
            }
            String net = ligne.trim();
            if (!net.isEmpty() && !net.startsWith("#")) {
                utiles.add(new LigneNumerotee(i + 1, net));
            }
        }
        return utiles;
    }

    private boolean estDebutBloc(String ligne) {
        String[] tokens = parseurEnTete.decouper(ligne);
        if (tokens.length == 0) {
            return false;
        }
        String premier = tokens[0].toUpperCase(Locale.ROOT);
        return "TONDEUSE".equals(premier) || "ASPIRATEUR".equals(premier) || "DRONE".equals(premier);
    }

    private boolean estEntier(String token) {
        try {
            Integer.parseInt(token);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static final class LigneNumerotee {
        private final int numero;
        private final String texte;

        private LigneNumerotee(int numero, String texte) {
            this.numero = numero;
            this.texte = texte;
        }
    }
}
