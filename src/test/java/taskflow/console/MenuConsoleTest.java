package taskflow.console;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import taskflow.modele.Priorite;
import taskflow.modele.Statut;
import taskflow.service.GestionTachesImpl;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class MenuConsoleTest {

    @TempDir
    Path dossierTemporaire;

    private final GestionTachesImpl gestion =
        new GestionTachesImpl();

    private Path fichierSauvegarde() {
        return dossierTemporaire.resolve("taches.tf1");
    }

    private String executerMenu(String saisies) {

        InputStream entreeOriginale = System.in;
        PrintStream sortieOriginale = System.out;

        ByteArrayOutputStream sortie =
            new ByteArrayOutputStream();

        try {
            System.setIn(new ByteArrayInputStream(
                saisies.getBytes(Charset.defaultCharset())
            ));

            System.setOut(new PrintStream(
                sortie, true, StandardCharsets.UTF_8
            ));

            new MenuConsole(
                gestion,
                fichierSauvegarde(),
                dossierTemporaire.resolve("exports")
            ).executer();

            return sortie.toString(StandardCharsets.UTF_8);

        } finally {
            System.setIn(entreeOriginale);
            System.setOut(sortieOriginale);
        }
    }

    @Test
    void afficherListeVide() {

        String resultat = executerMenu("2\n0\nN\n");

        assertTrue(resultat.contains(
            "Aucune tâche enregistrée."
        ));
    }

    @Test
    void ajouterTacheAvecValeursParDefaut() {

        String resultat = executerMenu(
            "1\nPréparer le rapport\n\n\n0\nN\n"
        );

        assertEquals(1,
            gestion.obtenirToutesLesTaches().size());

        var tache = gestion.trouverParId(1);

        assertEquals("Préparer le rapport", tache.getTitre());
        assertEquals(Priorite.NORMALE, tache.getPriorite());
        assertNull(tache.getEcheance());

        assertTrue(resultat.contains("Tâche ajoutée."));
    }

    @Test
    void ajouterTacheAvecPrioriteEtEcheance() {

        executerMenu(
            "1\nProjet\nElevee\n2027-12-15\n0\nN\n"
        );

        var tache = gestion.trouverParId(1);

        assertEquals(Priorite.ELEVEE, tache.getPriorite());

        assertEquals(
            LocalDate.of(2027, 12, 15),
            tache.getEcheance()
        );
    }

    @Test
    void afficherTachesExistantes() {

        gestion.ajouterTache(
            "Projet", Priorite.NORMALE, null
        );

        String resultat = executerMenu("2\n0\nN\n");

        assertTrue(resultat.contains("Projet"));

        assertTrue(resultat.contains(
            "Nombre total de tâches : 1"
        ));
    }

    @Test
    void terminerTache() {

        gestion.ajouterTache(
            "Projet", Priorite.NORMALE, null
        );

        executerMenu("3\n1\n0\nN\n");

        assertEquals(
            Statut.TERMINEE,
            gestion.trouverParId(1).getStatut()
        );
    }

    @Test
    void terminerTacheDejaTerminee() {

        gestion.ajouterTache(
            "Projet", Priorite.NORMALE, null
        );

        gestion.terminerTache(1);

        String resultat = executerMenu("3\n1\n0\nN\n");

        assertTrue(resultat.contains(
            "Tâche déjà terminée."
        ));
    }

    @Test
    void modifierPriorite() {

        gestion.ajouterTache(
            "Projet", Priorite.NORMALE, null
        );

        executerMenu("4\n1\nBasse\n0\nN\n");

        assertEquals(
            Priorite.BASSE,
            gestion.trouverParId(1).getPriorite()
        );
    }

    @Test
    void ajouterEcheance() {

        gestion.ajouterTache(
            "Projet", Priorite.NORMALE, null
        );

        executerMenu("5\n1\n2027-12-15\n0\nN\n");

        assertEquals(
            LocalDate.of(2027, 12, 15),
            gestion.trouverParId(1).getEcheance()
        );
    }

    @Test
    void modifierEcheance() {

        gestion.ajouterTache(
            "Projet",
            Priorite.NORMALE,
            LocalDate.of(2027, 12, 15)
        );

        executerMenu("8\n1\n2027-12-20\n0\nN\n");

        assertEquals(
            LocalDate.of(2027, 12, 20),
            gestion.trouverParId(1).getEcheance()
        );
    }

    @Test
    void supprimerEcheance() {

        gestion.ajouterTache(
            "Projet",
            Priorite.NORMALE,
            LocalDate.of(2027, 12, 15)
        );

        executerMenu("6\n1\n0\nN\n");

        assertNull(
            gestion.trouverParId(1).getEcheance()
        );
    }

    @Test
    void supprimerEcheanceAbsente() {

        gestion.ajouterTache(
            "Projet", Priorite.NORMALE, null
        );

        String resultat = executerMenu("6\n1\n0\nN\n");

        assertTrue(resultat.contains(
            "Cette tâche ne possède aucune échéance."
        ));
    }

    @Test
    void sauvegarderTaches() {

        gestion.ajouterTache(
            "Projet", Priorite.NORMALE, null
        );

        String resultat = executerMenu("7\n0\nN\n");

        assertTrue(Files.exists(fichierSauvegarde()));

        assertTrue(resultat.contains(
            "Les tâches ont été sauvegardées avec succès."
        ));
    }

    @Test
    void exporterVersExcel() {

        gestion.ajouterTache(
            "Projet", Priorite.NORMALE, null
        );

        String resultat = executerMenu(
            "9\nrapport.xlsx\n0\nN\n"
        );

        assertTrue(Files.exists(
            dossierTemporaire.resolve("exports/rapport.xlsx")
        ));

        assertTrue(resultat.contains("Export réussi"));
    }

    @Test
    void exporterAvecNomParDefaut() {

        executerMenu("9\n\n0\nN\n");

        assertTrue(Files.exists(
            dossierTemporaire.resolve("exports/taches.xlsx")
        ));
    }

    @Test
    void refuserChoixInvalide() {

        String resultat = executerMenu("99\n0\nN\n");

        assertTrue(resultat.contains("Choix inconnu."));
    }

    @Test
    void refuserPrioriteInvalide() {

        String resultat = executerMenu(
            "1\nProjet\nUrgente\n0\nN\n"
        );

        assertTrue(resultat.contains("Priorité invalide."));

        assertTrue(
            gestion.obtenirToutesLesTaches().isEmpty()
        );
    }

    @Test
    void refuserFormatDateInvalide() {

        String resultat = executerMenu(
            "1\nProjet\nNormale\n15/12/2027\n0\nN\n"
        );

        assertTrue(resultat.contains(
            "Format AAAA-MM-JJ attendu."
        ));
    }

    @Test
    void refuserDateImpossible() {

        String resultat = executerMenu(
            "1\nProjet\nNormale\n2027-02-30\n0\nN\n"
        );

        assertTrue(resultat.contains("Date impossible."));
    }

    @Test
    void refuserIdentifiantInconnu() {

        String resultat = executerMenu("3\n999\n0\nN\n");

        assertTrue(resultat.contains("Identifiant inconnu"));
    }

    @Test
    void quitterSansSauvegarder() {

        String resultat = executerMenu("0\nN\n");

        assertFalse(Files.exists(fichierSauvegarde()));

        assertTrue(resultat.contains("Au revoir !"));
    }

    @Test
    void quitterAvecSauvegarde() {

        gestion.ajouterTache(
            "Projet", Priorite.NORMALE, null
        );

        String resultat = executerMenu("0\nO\n");

        assertTrue(Files.exists(fichierSauvegarde()));

        assertTrue(resultat.contains("Sauvegarde réussie."));
    }

    @Test
    void refuserReponseFermetureInvalide() {

        String resultat = executerMenu("0\nX\n0\nN\n");

        assertTrue(resultat.contains(
            "Réponse invalide. Fermeture annulée."
        ));
    }

    @Test
    void gererInterruptionSaisie() {

        String resultat = executerMenu("");

        assertTrue(resultat.contains("Entrée interrompue."));
    }
}