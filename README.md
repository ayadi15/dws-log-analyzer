# LaserIO Log Analyzer

Outil d'analyse de logs pour la société DWS Engraving.
Ce programme analyse un fichier de logs techniques (`logs-laserio-test.txt`) pour en extraire un diagnostic, l'historique des états et l'état final de la machine.

## Prérequis
* Java 21 installé.
* Maven (optionnel, le projet peut être lancé via un IDE).

## Installation & Lancement

1. Cloner le projet ou télécharger les sources.
2. Assurez-vous que le fichier `logs-laserio-test.txt` est présent à la racine du projet.
3. Compiler et lancer :

### Via un IDE (VS Code, Eclipse, IntelliJ)
* Ouvrir le projet.
* Lancer la classe `com.dws.LogAnalyzer`.

### Via la ligne de commande (si Java est dans le PATH)
```bash
javac src/main/java/com/dws/LogAnalyzer.java
java -cp src/main/java com.dws.LogAnalyzer