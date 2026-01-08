package com.dws;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class LogAnalyzer {
    public static void main(String[] args) {
        System.out.println("Démarrage de l'analyseur de logs...");
        
        // On vérifie juste qu'on arrive à lire le fichier
        try {
            List<String> lines = Files.readAllLines(Path.of("logs-laserio-test.txt"));
            System.out.println("Fichier lu avec succès : " + lines.size() + " lignes.");
        } catch (IOException e) {
            System.err.println("Erreur de lecture du fichier : " + e.getMessage());
        }
    }
}