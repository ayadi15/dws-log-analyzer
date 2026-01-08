package com.dws;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogAnalyzer {

    // Regex 1 : Pour les dates et niveaux (INFO, WARN...)
    private static final Pattern LOG_PATTERN = Pattern.compile("^(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3}) .*? (INFO|WARN|ERROR|DEBUG) .*");
    
    // Regex 2 (Nouveau) : Pour capturer "[Composant] Entering state NomDeLÉtat"
    private static final Pattern STATE_PATTERN = Pattern.compile("\\[(Machine|PLC|Controller)\\] Entering state (\\w+)");

    public static void main(String[] args) {
        Path logFile = Path.of("logs-laserio-test.txt");

        try {
            List<String> lines = Files.readAllLines(logFile);
            
            // 1. On lance les statistiques (Partie 1)
            analyzeStatistics(lines);
            
            System.out.println("\n" + "=".repeat(40) + "\n");
            
            // 2. On lance l'analyse des états (Partie 2)
            analyzeStateChanges(lines);
            
        } catch (IOException e) {
            System.err.println("Erreur de lecture : " + e.getMessage());
        }
    }

    private static void analyzeStatistics(List<String> lines) {
        int countWarn = 0;
        int countError = 0;
        String lastTimestamp = "N/A";
        List<String> recentProblems = new ArrayList<>();

        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            Matcher matcher = LOG_PATTERN.matcher(line);
            if (matcher.find()) {
                lastTimestamp = matcher.group(1);
                String level = matcher.group(2);
                if ("WARN".equals(level) || "ERROR".equals(level)) {
                    if ("WARN".equals(level)) countWarn++;
                    if ("ERROR".equals(level)) countError++;
                    recentProblems.add(line);
                }
            }
        }

        System.out.println("--- DIAGNOSTIC RAPIDE ---");
        System.out.println("Nombre total de lignes : " + lines.size());
        System.out.println("WARN : " + countWarn + " | ERROR : " + countError);
        System.out.println("Dernier événement : " + lastTimestamp);
        
        System.out.println("\n--- 5 Derniers WARN/ERROR ---");
        int start = Math.max(0, recentProblems.size() - 5);
        for (int i = start; i < recentProblems.size(); i++) {
            System.out.println(recentProblems.get(i));
        }
    }

    // --- NOUVELLE FONCTIONNALITÉ ---
    private static void analyzeStateChanges(List<String> lines) {
        System.out.println("--- SUIVI DES ÉTATS (FSM) ---");

        // On crée une boite pour ranger la liste des états de chaque composant
        // LinkedHashMap permet de garder l'ordre d'insertion (Machine, puis PLC, puis Controller)
        Map<String, List<String>> history = new LinkedHashMap<>();
        history.put("Machine", new ArrayList<>());
        history.put("PLC", new ArrayList<>());
        history.put("Controller", new ArrayList<>());

        for (String line : lines) {
            // On cherche si la ligne contient "Entering state..."
            Matcher matcher = STATE_PATTERN.matcher(line);
            if (matcher.find()) {
                String component = matcher.group(1); // Ex: Machine
                String state = matcher.group(2);     // Ex: MachineIdleState

                // Si le composant est connu (Machine, PLC ou Controller), on ajoute l'état à sa liste
                if (history.containsKey(component)) {
                    List<String> states = history.get(component);
                    
                    // ON VÉRIFIE LES DOUBLONS :
                    // On ajoute seulement si la liste est vide OU si l'état est différent du précédent
                    if (states.isEmpty() || !states.getLast().equals(state)) {
                        states.add(state);
                    }
                }
            }
        }

        // Affichage des résultats
        for (Map.Entry<String, List<String>> entry : history.entrySet()) {
            String componentName = entry.getKey();
            List<String> states = entry.getValue();

            System.out.println(componentName + " states:");
            for (String state : states) {
                System.out.println("  - " + state);
            }
            System.out.println(); // Saut de ligne pour aérer
        }
    }
}