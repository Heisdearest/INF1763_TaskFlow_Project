package taskflow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

@Isolated
class MainTest {

    @TempDir
    Path dossierTemporaire;

    private Path fichierDonnees() {
        return dossierTemporaire.resolve("taches.tf1");
    }

    private String executerMain(String saisies) {

        InputStream entreeOriginale = System.in;
        PrintStream sortieOriginale = System.out;

        Properties proprietesOriginales =
            (Properties) System.getProperties().clone();

        ByteArrayOutputStream sortie =
            new ByteArrayOutputStream();

        try {

            System.setProperty(
                "taskflow.donnees",
                fichierDonnees().toString()
            );

            System.setProperty(
                "taskflow.exports",
                dossierTemporaire.resolve("exports").toString()
            );

            System.setProperty(
                "rapports.cle",
                "cle-fictive-test"
            );

            System.setProperty(
                "rapports.url",
                "https://example.invalid"
            );

            System.setIn(new ByteArrayInputStream(
                saisies.getBytes(StandardCharsets.UTF_8)
            ));

            System.setOut(new PrintStream(
                sortie, true, StandardCharsets.UTF_8
            ));

            Main.main(new String[0]);

            return sortie.toString(StandardCharsets.UTF_8);

        } finally {

            System.setIn(entreeOriginale);
            System.setOut(sortieOriginale);
            System.setProperties(proprietesOriginales);
        }
    }

    @Test
    void demarrerSansFichierSauvegarde() {

        assertFalse(Files.exists(fichierDonnees()));

        String resultat = executerMain("2\n0\nN\n");

        assertTrue(resultat.contains(
            "Aucune tâche enregistrée."
        ));

        assertFalse(Files.exists(fichierDonnees()));
    }

    @Test
    void demarrerAvecFichierVide() throws IOException {

        Files.writeString(
            fichierDonnees(),
            "TF1\n",
            StandardCharsets.UTF_8
        );

        String resultat = executerMain("2\n0\nN\n");

        assertTrue(resultat.contains(
            "Aucune tâche enregistrée."
        ));
    }

    @Test
    void chargerUneTacheExistante() throws IOException {

        Files.writeString(
            fichierDonnees(),
            "TF1\n1|UHJvamV0|NORMALE||A_FAIRE\n",
            StandardCharsets.UTF_8
        );

        String resultat = executerMain("2\n0\nN\n");

        assertTrue(resultat.contains("Projet"));

        assertTrue(resultat.contains(
            "Nombre total de tâches : 1"
        ));
    }

    @Test
    void quitterSansModifierLesDonnees() throws IOException {

        Files.writeString(
            fichierDonnees(),
            "TF1\n1|UHJvamV0|NORMALE||A_FAIRE\n",
            StandardCharsets.UTF_8
        );

        byte[] contenuAvant =
            Files.readAllBytes(fichierDonnees());

        executerMain("0\nN\n");

        assertArrayEquals(
            contenuAvant,
            Files.readAllBytes(fichierDonnees())
        );
    }

    @Test
    void quitterAvecSauvegarde() {

        executerMain("0\nO\n");

        assertTrue(Files.exists(fichierDonnees()));
    }

    @Test
    void sauvegarderUneNouvelleTache() throws IOException {

        executerMain(
            "1\nProjet\nNormale\n\n0\nO\n"
        );

        assertTrue(Files.exists(fichierDonnees()));

        String contenu = Files.readString(
            fichierDonnees(),
            StandardCharsets.UTF_8
        );

        assertTrue(contenu.contains("TF1"));

        assertTrue(contenu.contains(
            "1|UHJvamV0|NORMALE||A_FAIRE"
        ));
    }
}