package taskflow.console;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

import taskflow.modele.*;
import taskflow.service.GestionTaches;
import taskflow.stockage.SauvegardeTaches;

public final class MenuConsole {

    private static final DateTimeFormatter DATE =
        DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);

    private static final String SEPARATEUR_TACHES =
        "--------------------------------------";

    private final GestionTaches gestion;
    private final Path fichier;
    private final Scanner scanner = new Scanner(System.in);

    public MenuConsole(GestionTaches gestion, Path fichier) {
        this.gestion = gestion;
        this.fichier = fichier;
    }

    private boolean afficherMessageSiListeVide(
            java.util.List<Tache> liste) {

        if (liste.isEmpty()) {

            System.out.println("Aucune tâche enregistrée.");

            System.out.println(
                "Utilisez l'option 1 pour ajouter votre première tâche."
            );

            return true;
        }

        return false;
    }

    private String demander(String question) {

        System.out.print(question);

        if (!scanner.hasNextLine()) {
            throw new IllegalStateException(
                "Entrée interrompue."
            );
        }

        return scanner.nextLine().strip();
    }

    private int id() {

        return Integer.parseInt(
            demander("Identifiant : ")
        );
    }

    private Priorite priorite(boolean facultative) {

        String saisie = demander(
            "Priorité (Basse/Normale/Élevée)"
            + (facultative ? " [Normale]" : "")
            + " : "
        );

        if (facultative && saisie.isEmpty()) {
            return Priorite.NORMALE;
        }

        return switch (
            saisie.toLowerCase(java.util.Locale.ROOT)
        ) {
            case "basse" -> Priorite.BASSE;
            case "normale" -> Priorite.NORMALE;
            case "élevée", "elevee" -> Priorite.ELEVEE;

            default -> throw new IllegalArgumentException(
                "Priorité invalide."
            );
        };
    }

    private LocalDate date(boolean facultative) {

        String saisie = demander(
            "Échéance (AAAA-MM-JJ)"
            + (facultative ? " [vide = aucune]" : "")
            + " : "
        );

        if (facultative && saisie.isEmpty()) {
            return null;
        }

        if (!saisie.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException(
                "Format AAAA-MM-JJ attendu."
            );
        }

        try {

            return LocalDate.parse(saisie, DATE);

        } catch (DateTimeParseException e) {

            throw new IllegalArgumentException(
                "Date impossible."
            );
        }
    }

    // Afficher les options du menu.
    private void afficherMenu() {

        System.out.println("\n=== TaskFlow ===");
        System.out.println("1 - Ajouter une tâche");
        System.out.println("2 - Afficher les tâches");
        System.out.println("3 - Terminer une tâche");
        System.out.println("4 - Modifier la priorité");
        System.out.println("5 - Ajouter une échéance");
        System.out.println("6 - Retirer une échéance");
        System.out.println("7 - Sauvegarder");
        System.out.println("8 - Modifier une échéance");
        System.out.println("0 - Quitter");
    }

    // Option 1 : ajouter une tâche.
    private void ajouterTache() {

        String titre = demander("Titre : ");
        Priorite p = priorite(true);
        LocalDate d = date(true);

        Tache tache = gestion.ajouterTache(titre, p, d);

        System.out.println(
            "Tâche ajoutée. Identifiant : " + tache.getId()
        );
    }

    // Option 2 : afficher les tâches.
    private void afficherTaches() {

        var liste = gestion.obtenirToutesLesTaches();

        if (!afficherMessageSiListeVide(liste)) {

            System.out.println(
                "\n========== LISTE DES TÂCHES =========="
            );

            for (Tache tache : liste) {

                System.out.println(SEPARATEUR_TACHES);

                System.out.println(
                    "Identifiant : " + tache.getId()
                );

                System.out.println(
                    "Titre       : " + tache.getTitre()
                );

                System.out.println(
                    "Priorité    : " + tache.getPriorite()
                );

                System.out.println(
                    "Statut      : " + tache.getStatut()
                );

                System.out.println(
                    "Échéance    : "
                    + (tache.getEcheance() == null
                        ? "Aucune"
                        : tache.getEcheance())
                );
            }

            System.out.println(SEPARATEUR_TACHES);

            System.out.println(
                "Nombre total de tâches : " + liste.size()
            );
        }
    }

    // Option 3 : terminer une tâche.
    private void terminerTache() {

        boolean modifie = gestion.terminerTache(id());

        System.out.println(
            modifie
                ? "Tâche terminée."
                : "Tâche déjà terminée."
        );
    }

    // Option 4 : modifier la priorité.
    private void modifierPriorite() {

        int identifiant = id();
        Priorite p = priorite(false);

        gestion.modifierPriorite(identifiant, p);

        System.out.println("Priorité modifiée.");
    }

    // Option 5 : ajouter une échéance.
    private void ajouterEcheance() {

        int identifiant = id();
        LocalDate nouvelleDate = date(false);

        gestion.ajouterEcheance(
            identifiant,
            nouvelleDate
        );

        System.out.println(
            "Date d'échéance ajoutée avec succès."
        );
    }

    // Option 6 : supprimer une échéance.
    private void supprimerEcheance() {

        int identifiant = id();

        boolean supprimee =
            gestion.supprimerEcheance(identifiant);

        if (supprimee) {

            System.out.println(
                "Date d'échéance supprimée avec succès."
            );

        } else {

            System.out.println(
                "Cette tâche ne possède aucune échéance."
            );
        }
    }

    // Option 7 : sauvegarder les tâches.
    private void sauvegarderTaches() {

        System.out.println(
            "Sauvegarde des tâches en cours..."
        );

        try {

            SauvegardeTaches.sauvegarder(
                fichier,
                gestion.obtenirToutesLesTaches()
            );

            System.out.println(
                "Les tâches ont été sauvegardées avec succès."
            );

        } catch (IOException e) {

            System.out.println(
                "ERREUR : la sauvegarde a échoué."
            );

            System.out.println(
                "Détail : " + e.getMessage()
            );

            System.out.println(
                "Vérifiez le dossier de destination "
                + "et les autorisations d'écriture."
            );

            System.out.println(
                "Les tâches restent disponibles "
                + "dans l'application."
            );
        }
    }

    // Option 8 : modifier une échéance.
    private void modifierEcheance() {

        int identifiant = id();
        LocalDate nouvelleDate = date(false);

        gestion.modifierEcheance(
            identifiant,
            nouvelleDate
        );

        System.out.println(
            "Date d'échéance modifiée avec succès."
        );
    }

    // Option 0 : gérer la fermeture de l'application.
    private boolean quitter() {

        String reponse = demander(
            "Voulez-vous sauvegarder avant de quitter ? (O/N) : "
        );

        if (reponse.equalsIgnoreCase("O")) {

            try {

                SauvegardeTaches.sauvegarder(
                    fichier,
                    gestion.obtenirToutesLesTaches()
                );

                System.out.println(
                    "Sauvegarde réussie."
                );

            } catch (IOException e) {

                System.err.println(
                    "Échec de sauvegarde : "
                    + e.getMessage()
                );

                System.out.println(
                    "Fermeture annulée pour éviter une perte de données."
                );

                return false;
            }

        } else if (!reponse.equalsIgnoreCase("N")) {

            System.out.println(
                "Réponse invalide. Fermeture annulée."
            );

            return false;
        }

        System.out.println(
            "Merci d'avoir utilisé TaskFlow. Au revoir !"
        );

        return true;
    }

    // Exécuter le menu principal.
    public void executer() {

        while (true) {

            afficherMenu();

            try {

                switch (demander("Choix : ")) {

                    case "1" -> ajouterTache();

                    case "2" -> afficherTaches();

                    case "3" -> terminerTache();

                    case "4" -> modifierPriorite();

                    case "5" -> ajouterEcheance();

                    case "6" -> supprimerEcheance();

                    case "7" -> sauvegarderTaches();

                    case "8" -> modifierEcheance();

                    case "0" -> {
                        if (quitter()) {
                            return;
                        }
                    }

                    default -> System.out.println(
                        "Choix inconnu."
                    );
                }

            } catch (IllegalArgumentException e) {

                System.out.println(
                    "Erreur : " + e.getMessage()
                );

            } catch (IllegalStateException e) {

                System.out.println(
                    "Fin de saisie : " + e.getMessage()
                );

                return;
            }
        }
    }
}