package parseur;

import commande.Instruction;
import commande.InstructionDeplacementSol;
import commande.InstructionDrone;
import enumerations.EDeplacement;
import exceptions.FormatFichierException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ParseurInstructions {

    private static final Set<String> COMMANDES_DRONE = new HashSet<>(Arrays.asList(
            "DECOLLER", "ATTERRIR", "MONTER", "DESCENDRE",
            "TOURNER", "STATIONNAIRE", "HORIZONTAL", "DIAGONAL", "ALLER", "RETOUR"
    ));

    public List<Instruction<?>> parserSequenceSol(String sequence, String typeRobot, int numeroLigne)
            throws FormatFichierException {
        String net = sequence.trim();
        if (net.isEmpty()) {
            throw new FormatFichierException("Ligne " + numeroLigne + " : séquence d'instructions vide.");
        }
        String premierMot = net.split("\\s+")[0].toUpperCase(Locale.ROOT);
        if (COMMANDES_DRONE.contains(premierMot)) {
            throw new FormatFichierException(
                    "Ligne " + numeroLigne + " : instruction '" + premierMot
                            + "' incompatible avec le robot " + typeRobot + ".");
        }
        if (net.contains(" ")) {
            throw new FormatFichierException(
                    "Ligne " + numeroLigne + " : les instructions au sol doivent être concaténées (ex. GAGAGAGAA).");
        }
        List<Instruction<?>> instructions = new ArrayList<>();
        String upper = net.toUpperCase(Locale.ROOT);
        for (int i = 0; i < upper.length(); i++) {
            String lettre = String.valueOf(upper.charAt(i));
            try {
                EDeplacement cmd = EDeplacement.valueOf(lettre);
                instructions.add(new InstructionDeplacementSol(cmd));
            } catch (IllegalArgumentException e) {
                throw new FormatFichierException(
                        "Ligne " + numeroLigne + " : instruction inconnue '" + lettre
                                + "' pour " + typeRobot + ". Commandes acceptées : A, G, D.", e);
            }
        }
        return instructions;
    }

    public Instruction<?> parserInstructionDrone(String ligne, int numeroLigne) throws FormatFichierException {
        String[] tokens = ligne.trim().split("\\s+");
        String motCle = tokens[0].toUpperCase(Locale.ROOT);
        switch (motCle) {
            case "DECOLLER":
                verifierArite(tokens, 1, motCle, numeroLigne);
                return InstructionDrone.decoller();
            case "ATTERRIR":
                verifierArite(tokens, 1, motCle, numeroLigne);
                return InstructionDrone.atterrir();
            case "TOURNER":
                verifierArite(tokens, 1, motCle, numeroLigne);
                return InstructionDrone.tourner();
            case "STATIONNAIRE":
                verifierArite(tokens, 1, motCle, numeroLigne);
                return InstructionDrone.volStationnaire();
            case "RETOUR":
                verifierArite(tokens, 1, motCle, numeroLigne);
                return InstructionDrone.retourPointDeDepart();
            case "MONTER":
                verifierArite(tokens, 2, motCle, numeroLigne);
                return InstructionDrone.monter(parserEntier(tokens[1], motCle, numeroLigne));
            case "DESCENDRE":
                verifierArite(tokens, 2, motCle, numeroLigne);
                return InstructionDrone.descendre(parserEntier(tokens[1], motCle, numeroLigne));
            case "HORIZONTAL":
                verifierArite(tokens, 3, motCle, numeroLigne);
                return InstructionDrone.deplacerHorizontalement(
                        parserEntier(tokens[1], motCle, numeroLigne),
                        parserEntier(tokens[2], motCle, numeroLigne));
            case "DIAGONAL":
                verifierArite(tokens, 4, motCle, numeroLigne);
                return InstructionDrone.deplacerDiagonalement(
                        parserEntier(tokens[1], motCle, numeroLigne),
                        parserEntier(tokens[2], motCle, numeroLigne),
                        parserEntier(tokens[3], motCle, numeroLigne));
            case "ALLER":
                verifierArite(tokens, 4, motCle, numeroLigne);
                return InstructionDrone.allerA(
                        parserEntier(tokens[1], motCle, numeroLigne),
                        parserEntier(tokens[2], motCle, numeroLigne),
                        parserEntier(tokens[3], motCle, numeroLigne));
            default:
                if (estSequenceSol(motCle)) {
                    throw new FormatFichierException(
                            "Ligne " + numeroLigne + " : instruction '" + motCle
                                    + "' incompatible avec le robot DRONE.");
                }
                throw new FormatFichierException(
                        "Ligne " + numeroLigne + " : instruction de drone inconnue '" + tokens[0] + "'.");
        }
    }

    private void verifierArite(String[] tokens, int attendu, String motCle, int numeroLigne)
            throws FormatFichierException {
        if (tokens.length != attendu) {
            throw new FormatFichierException(
                    "Ligne " + numeroLigne + " : nombre de paramètres invalide pour " + motCle
                            + " (attendu : " + (attendu - 1) + ", reçu : " + (tokens.length - 1) + ").");
        }
    }

    private int parserEntier(String valeur, String motCle, int numeroLigne) throws FormatFichierException {
        try {
            return Integer.parseInt(valeur);
        } catch (NumberFormatException e) {
            throw new FormatFichierException(
                    "Ligne " + numeroLigne + " : paramètre entier invalide pour " + motCle
                            + " : '" + valeur + "'.", e);
        }
    }

    private boolean estSequenceSol(String mot) {
        if (mot.isEmpty()) {
            return false;
        }
        for (int i = 0; i < mot.length(); i++) {
            char c = mot.charAt(i);
            if (c != 'A' && c != 'G' && c != 'D') {
                return false;
            }
        }
        return true;
    }
}
