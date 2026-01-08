package com.dws;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogAnalyzer {

    // Regex 1 : Pour les dates et niveaux (INFO, WARN...)
    private static final Pattern LOG_PATTERN = Pattern.compile("^(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3}) .*? (INFO|WARN|ERROR|DEBUG) .*");
    
    // Regex 2 : Pour capturer "[Composant] Entering state NomDeLÉtat"
    private static final Pattern STATE_PATTERN = Pattern.compile("\\[(Machine|PLC|Controller)\\] Entering state (\\w+)");

    public static void main(String[] args) {
        Path logFile = Path.of("logs-laserio-test.txt");

        try {
            List<String> lines = Files.readAllLines(logFile);
            
            // 1. Statistiques
            analyzeStatistics(lines);
            System.out.println("\n" + "=".repeat(40) + "\n");
            
            // 2. Historique des états
            analyzeStateChanges(lines);
            System.out.println("\n" + "=".repeat(40) + "\n");

            // 3. État final (Snapshot) - NOUVEAU
            analyzeFinalState(lines);
            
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
        System.out.println("Nombre total de lignes logs analysées : " + lines.size());
        System.out.println("Nombre de logs :");
        System.out.println("  WARN  : " + countWarn);
        System.out.println("  ERROR : " + countError);
        System.out.println("Timestamp du dernier événement : " + lastTimestamp);
        
        System.out.println("\nLes 5 derniers événements WARN ou ERROR (les plus récents) :");
        int start = Math.max(0, recentProblems.size() - 5);
        for (int i = start; i < recentProblems.size(); i++) {
            System.out.println(recentProblems.get(i));
        }
    }

    private static void analyzeStateChanges(List<String> lines) {
        System.out.println("--- HISTORIQUE DES ÉTATS (FSM) ---");

        Map<String, List<String>> history = new LinkedHashMap<>();
        history.put("Machine", new ArrayList<>());
        history.put("PLC", new ArrayList<>());
        history.put("Controller", new ArrayList<>());

        for (String line : lines) {
            Matcher matcher = STATE_PATTERN.matcher(line);
            if (matcher.find()) {
                String component = matcher.group(1);
                String state = matcher.group(2);

                if (history.containsKey(component)) {
                    List<String> states = history.get(component);
                    // Filtre anti-doublon consécutif
                    if (states.isEmpty() || !states.getLast().equals(state)) {
                        states.add(state);
                    }
                }
            }
        }

        for (Map.Entry<String, List<String>> entry : history.entrySet()) {
            System.out.println(entry.getKey() + " states:");
            for (String state : entry.getValue()) {
                System.out.println("  - " + state);
            }
            System.out.println();
        }
    }

    // --- NOUVELLE MÉTHODE (PARTIE 3) ---
    private static void analyzeFinalState(List<String> lines) {
        // On utilise une Map pour stocker uniquement le DERNIER état connu
        Map<String, String> finalStates = new HashMap<>();

        for (String line : lines) {
            Matcher matcher = STATE_PATTERN.matcher(line);
            if (matcher.find()) {
                String component = matcher.group(1);
                String state = matcher.group(2);
                
                // .put() remplace la valeur précédente. 
                // À la fin de la boucle, on aura donc le dernier état.
                finalStates.put(component, state);
            }
        }

        System.out.println("Final states:");
        // On force l'ordre d'affichage pour coller à l'image (Machine, puis PLC, puis Controller)
        String[] order = {"Machine", "PLC", "Controller"};
        
        for (String component : order) {
            // On utilise %-12s pour aligner le texte (padding)
            String state = finalStates.getOrDefault(component, "Unknown");
            System.out.printf("- %-12s : %s%n", component, state);
        }
    }
}