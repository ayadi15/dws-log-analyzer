package com.dws;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogAnalyzer {

    // Regex pour capturer la date (groupe 1) et le niveau (groupe 2)
    // On capture tout ce qui ressemble à : "2026-01-06 12:08:24.358 ... INFO ..."
    private static final Pattern LOG_PATTERN = Pattern.compile("^(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3}) .*? (INFO|WARN|ERROR|DEBUG) .*");

    public static void main(String[] args) {
        Path logFile = Path.of("logs-laserio-test.txt");

        try {
            List<String> lines = Files.readAllLines(logFile);
            analyzeStatistics(lines);
        } catch (IOException e) {
            System.err.println("Erreur critique : Impossible de lire le fichier de logs (" + e.getMessage() + ")");
        }
    }

    private static void analyzeStatistics(List<String> lines) {
        int countWarn = 0;
        int countError = 0;
        String lastTimestamp = "Aucun événement détecté";
        List<String> recentProblems = new ArrayList<>();

        // On parcourt toutes les lignes
        for (String line : lines) {
            // On ignore les lignes vides ou purement décoratives (ex: le logo DWS)
            if (line.trim().isEmpty()) continue;

            Matcher matcher = LOG_PATTERN.matcher(line);
            if (matcher.find()) {
                String timestamp = matcher.group(1);
                String level = matcher.group(2);

                // On met à jour le dernier timestamp rencontré
                lastTimestamp = timestamp;

                // Si c'est un WARN ou un ERROR, on compte et on stocke la ligne
                if ("WARN".equals(level) || "ERROR".equals(level)) {
                    if ("WARN".equals(level)) countWarn++;
                    if ("ERROR".equals(level)) countError++;
                    recentProblems.add(line);
                }
            }
        }

        // --- Affichage du Diagnostic (conforme au PDF) ---
        System.out.println("--- DIAGNOSTIC RAPIDE ---");
        System.out.println("Nombre total de lignes logs analysées : " + lines.size());
        
        System.out.println("Nombre de logs :");
        System.out.println("  WARN  : " + countWarn);
        System.out.println("  ERROR : " + countError);
        
        System.out.println("Timestamp du dernier événement : " + lastTimestamp);

        System.out.println("\nLes 5 derniers événements WARN ou ERROR (les plus récents) :");
        // Logique pour n'afficher que les 5 derniers max
        int startIndex = Math.max(0, recentProblems.size() - 5);
        for (int i = startIndex; i < recentProblems.size(); i++) {
            System.out.println(recentProblems.get(i));
        }
    }
}