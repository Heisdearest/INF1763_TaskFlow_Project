package taskflow.console;
 
import taskflow.export.ExcelExporter;
import taskflow.modele.Priorite;
import taskflow.modele.Tache;
import taskflow.rapports.ResumeTaches;
import taskflow.rapports.ServiceRapports;
import taskflow.service.GestionTaches;
import taskflow.stockage.SauvegardeTaches;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
 
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.nio.file.Files;
 
public class MenuConsole {
 
    private static final Logger LOGGER =
        LoggerFactory.getLogger(MenuConsole.class);
 
    private static final DateTimeFormatter DATE =
        DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);
 
    private static final String SEPARATEUR_TACHES =
        "--------------------------------------";
 
    private final GestionTaches gestion;
    private final Path fichier;
    private final Path dossierExports;
    private final ServiceRapports serviceRapports;
    private final Scanner scanner = new Scanner(System.in);

    public MenuConsole(GestionTaches gestion, Path fichier) {
        this(gestion, fichier, Path.of("."));
    }

    public MenuConsole(
        GestionTaches gestion,
        Path fichier,
        Path dossierExports
    ) {
        this(gestion, fichier, dossierExports, null);
    }

    /**
     * @param serviceRapports service utilisé par l'option 10;
     *                        null si aucun service n'est configuré
     */
    public MenuConsole(
        GestionTaches gestion,
        Path fichier,
        Path dossierExports,
        ServiceRapports serviceRapports
    ) {
        this.gestion = gestion;
        this.fichier = fichier;
        this.dossierExports = dossierExports;
        this.serviceRapports = serviceRapports;
    }
 
    private boolean afficherMessageSiListeVide(List<Tache> liste) {
 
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
 
        return switch (saisie.toLowerCase(Locale.ROOT)) {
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
        System.out.println("9 - Exporter vers Excel");
        System.out.println("10 - Envoyer un résumé des tâches");
        System.out.println("0 - Quitter");
    }
 
    private void ajouterTache() {
 
        String titre = demander("Titre : ");
        Priorite p = priorite(true);
        LocalDate d = date(true);
 
        Tache tache = gestion.ajouterTache(titre, p, d);
 
        System.out.println(
            "Tâche ajoutée. Identifiant : " + tache.getId()
        );
    }
 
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
 
    private void terminerTache() {
 
        int identifiant = id();
        boolean modifie = gestion.terminerTache(identifiant);
 
        if (modifie) {
            System.out.println("Tâche terminée.");
        } else {
            LOGGER.warn(
                "Tentative de terminer une tâche déjà terminée."
            );
            System.out.println("Tâche déjà terminée.");
        }
    }
 
    private void modifierPriorite() {
 
        int identifiant = id();
        Priorite p = priorite(false);
 
        gestion.modifierPriorite(identifiant, p);
 
        System.out.println("Priorité modifiée.");
    }
 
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
 
    private void sauvegarderTaches() {
 
        System.out.println(
            "Sauvegarde des tâches en cours..."
        );
 
        try {
            List<Tache> taches = gestion.obtenirToutesLesTaches();
 
            SauvegardeTaches.sauvegarder(
                fichier,
                taches
            );
 
            LOGGER.info(
                "Sauvegarde réussie : {} tâche(s).",
                taches.size()
            );
 
            System.out.println(
                "Les tâches ont été sauvegardées avec succès."
            );
        } catch (IOException e) {
            LOGGER.error(
                "Échec de la sauvegarde. Type d'erreur : {}",
                e.getClass().getSimpleName()
            );
 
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
 
    private void exporterExcel() {

        String nom = demander(
            "Nom du fichier Excel [taches.xlsx] : "
        );

        if (nom.isEmpty()) {
            nom = "taches.xlsx";
        }

        try {
            Path cheminDestination = dossierExports.resolve(nom);

            Files.createDirectories(
                cheminDestination.toAbsolutePath().getParent()
            );

            File destination = cheminDestination.toFile();

            List<Tache> taches =
                gestion.obtenirToutesLesTaches();

            File fichierExporte =
                new ExcelExporter().exporter(
                    taches,
                    destination
                );

            LOGGER.info(
                "Export Excel réussi : {} tâche(s).",
                taches.size()
            );

            System.out.println(
                "Export réussi : " + taches.size()
                + " tâche(s) dans "
                + fichierExporte.getAbsolutePath()
            );
        } catch (java.nio.file.InvalidPathException e) {
            LOGGER.error(
                "Échec de l'export Excel : chemin invalide."
            );

            System.out.println(
                "ERREUR : le chemin de destination est invalide."
            );

            System.out.println(
                "Vérifiez le nom du fichier et réessayez."
            );
        } catch (java.nio.file.AccessDeniedException e) {
            LOGGER.error(
                "Échec de l'export Excel : accès refusé."
            );

            System.out.println(
                "ERREUR : accès au fichier refusé."
            );

            System.out.println(
                "Vérifiez les permissions d'écriture "
                + "et assurez-vous que le fichier "
                + "n'est pas ouvert dans Excel."
            );
        } catch (IOException e) {
            LOGGER.error(
                "Échec de l'export Excel. Type d'erreur : {}",
                e.getClass().getSimpleName()
            );

            System.out.println(
                "ERREUR : l'export a échoué."
            );

            System.out.println(
                "Détail : " + e.getMessage()
            );

            System.out.println(
                "Vérifiez le chemin de destination, "
                + "les permissions d'écriture et assurez-vous "
                + "que le fichier n'est pas ouvert dans Excel."
            );
        } catch (SecurityException e) {
            LOGGER.error(
                "Échec de l'export Excel : accès non autorisé."
            );

            System.out.println(
                "ERREUR : vous ne disposez pas "
                + "des autorisations nécessaires."
            );
        } catch (RuntimeException e) {
            LOGGER.error(
                "Échec inattendu de l'export Excel. Type : {}",
                e.getClass().getSimpleName()
            );

            System.out.println(
                "ERREUR : une erreur inattendue "
                + "est survenue pendant l'exportation."
            );
        }
    }
 
    private void envoyerResume() {

        ResumeTaches resume = ResumeTaches.calculer(
            gestion.obtenirToutesLesTaches(),
            LocalDate.now()
        );

        System.out.println(
            "\n========== RÉSUMÉ DES TÂCHES =========="
        );

        if (resume.estVide()) {
            System.out.println("Aucune tâche enregistrée.");
        }

        System.out.println(
            "Tâches à faire   : " + resume.getNombreAFaire()
        );
        System.out.println(
            "Tâches terminées : " + resume.getNombreTerminees()
        );
        System.out.println(
            "Tâches en retard : " + resume.getNombreEnRetard()
        );
        System.out.println(
            "Nombre total     : " + resume.getNombreTotal()
        );
        System.out.println(SEPARATEUR_TACHES);

        if (serviceRapports == null) {
            LOGGER.warn(
                "Envoi du résumé impossible : service de rapports absent."
            );

            System.out.println(
                "Service de rapports non configuré : "
                + "le résumé n'a pas été envoyé."
            );

            return;
        }

        for (String ligne : serviceRapports.simulerEnvoi(resume)) {
            System.out.println(ligne);
        }

        LOGGER.info(
            "Résumé envoyé (simulation) vers {} : {} tâche(s).",
            serviceRapports.getUrl(),
            resume.getNombreTotal()
        );
    }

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
 
    private boolean quitter() {
 
        String reponse = demander(
            "Voulez-vous sauvegarder avant de quitter ? (O/N) : "
        );
 
        if (reponse.equalsIgnoreCase("O")) {
            try {
                List<Tache> taches = gestion.obtenirToutesLesTaches();
 
                SauvegardeTaches.sauvegarder(
                    fichier,
                    taches
                );
 
                LOGGER.info(
                    "Sauvegarde avant fermeture réussie : {} tâche(s).",
                    taches.size()
                );
 
                System.out.println("Sauvegarde réussie.");
            } catch (IOException e) {
                LOGGER.error(
                    "Échec de la sauvegarde avant fermeture. Type : {}",
                    e.getClass().getSimpleName()
                );
 
                System.err.println(
                    "Échec de sauvegarde : " + e.getMessage()
                );
 
                System.out.println(
                    "Fermeture annulée pour éviter une perte de données."
                );
 
                return false;
            }
        } else if (!reponse.equalsIgnoreCase("N")) {
            LOGGER.warn(
                "Réponse de fermeture invalide."
            );
 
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
                    case "9" -> exporterExcel();
                    case "10" -> envoyerResume();
                    case "0" -> {
                        if (quitter()) {
                            return;
                        }
                    }
                    default -> {
                        LOGGER.warn(
                            "Choix de menu invalide."
                        );
 
                        System.out.println(
                            "Choix inconnu."
                        );
                    }
                }
            } catch (IllegalArgumentException e) {
                if (e.getMessage() != null
                    && e.getMessage().startsWith(
                        "Identifiant inconnu:"
                    )) {
                    LOGGER.warn(
                        "Identifiant de tâche inconnu."
                    );
                } else if (e.getMessage() != null
                    && e.getMessage().startsWith(
                        "Identifiant inconnu :"
                    )) {
                    LOGGER.warn(
                        "Identifiant de tâche inconnu."
                    );
                } else {
                    LOGGER.warn(
                        "Saisie ou opération invalide."
                    );
                }
 
                System.out.println(
                    "Erreur : " + e.getMessage()
                );
            } catch (IllegalStateException e) {
                LOGGER.warn(
                    "Interruption de la saisie ou état invalide."
                );
 
                System.out.println(
                    "Fin de saisie : " + e.getMessage()
                );
 
                return;
            }
        }
    }
}