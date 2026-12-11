
package taskflow.stockage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import taskflow.modele.Tache;
import taskflow.modele.Priorite;
import taskflow.modele.Statut;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests de chargement des tâches")
class ChargementTachesTest {

    @TempDir
    Path dossierTemporaire;

    // CT-01
    @Test
    @DisplayName("Retourner une liste vide si le fichier est absent")
    void chargerFichierAbsent() throws IOException {

        // Arrange
        Path fichier = dossierTemporaire.resolve("absent.tf1");

        // Act
        List<Tache> resultat = ChargementTaches.charger(fichier);

        // Assert
        assertAll(
                () -> assertNotNull(resultat),
                () -> assertTrue(resultat.isEmpty()),
                () -> assertFalse(Files.exists(fichier))
        );
    }

    // CT-02
    @Test
    @DisplayName("Refuser un chemin de chargement nul")
    void refuserCheminNul() {

        // Arrange
        Path fichier = null;

        // Act et Assert
        assertThrows(
                NullPointerException.class,
                () -> ChargementTaches.charger(fichier)
        );
    }

    // CT-03
    @Test
    @DisplayName("Refuser un dossier à la place d'un fichier")
    void refuserDossier() throws IOException {

        // Arrange
        Path dossier = dossierTemporaire.resolve("data");
        Files.createDirectory(dossier);

        // Act et Assert
        assertThrows(
                IOException.class,
                () -> ChargementTaches.charger(dossier)
        );
    }

    // CT-04
    @Test
    @DisplayName("Refuser un fichier dont l'encodage UTF-8 est invalide")
    void refuserEncodageInvalide() throws IOException {

        // Arrange
        Path fichier = dossierTemporaire.resolve("invalide.tf1");

        Files.write(
                fichier,
                new byte[] {
                    'T', 'F', '1', '\n',
                    (byte) 0xC3, (byte) 0x28
                }
        );

        // Act et Assert
        IOException erreur = assertThrows(
                IOException.class,
                () -> ChargementTaches.charger(fichier)
        );

        assertNotNull(erreur.getCause());
    }

    // CT-05
    @Test
    @DisplayName("Refuser un fichier complètement vide")
    void refuserFichierVide() throws IOException {

        // Arrange
        Path fichier = dossierTemporaire.resolve("vide.tf1");
        Files.createFile(fichier);

        // Act et Assert
        assertThrows(
                IOException.class,
                () -> ChargementTaches.charger(fichier)
        );
    }

    // CT-06
    @Test
    @DisplayName("Refuser un fichier dont l'en-tête est incorrect")
    void refuserEnteteIncorrect() throws IOException {

        // Arrange
        Path fichier = dossierTemporaire.resolve("invalide.tf1");

        Files.writeString(
                fichier,
                "TF2\n1|VGVzdA==|NORMALE||A_FAIRE",
                StandardCharsets.UTF_8
        );

        // Act et Assert
        assertThrows(
                IOException.class,
                () -> ChargementTaches.charger(fichier)
        );
    }

    // CT-07
    @Test
    @DisplayName("Charger une liste vide lorsque le fichier contient uniquement TF1")
    void chargerListeVide() throws IOException {

        // Arrange
        Path fichier = dossierTemporaire.resolve("vide.tf1");

        Files.writeString(
                fichier,
                "TF1\n",
                StandardCharsets.UTF_8
        );

        // Act
        List<Tache> resultat = ChargementTaches.charger(fichier);

        // Assert
        assertNotNull(resultat);
        assertTrue(resultat.isEmpty());
    }

    // CT-08
    @Test
    @DisplayName("Charger une tâche valide sans saut de ligne final")
    void chargerUneTacheValide() throws IOException {

        // Arrange
        Path fichier = dossierTemporaire.resolve("taches.tf1");

        Files.writeString(
                fichier,
                "TF1\n1|VGVzdA==|NORMALE|2026-12-20|A_FAIRE",
                StandardCharsets.UTF_8
        );

        // Act
        List<Tache> resultat = ChargementTaches.charger(fichier);

        // Assert
        assertEquals(1, resultat.size());

        Tache tache = resultat.get(0);

        assertAll(
                () -> assertEquals(1, tache.getId()),
                () -> assertEquals("Test", tache.getTitre()),
                () -> assertEquals(
                        Priorite.NORMALE,
                        tache.getPriorite()),
                () -> assertEquals(
                        LocalDate.of(2026, 12, 20),
                        tache.getEcheance()),
                () -> assertEquals(
                        Statut.A_FAIRE,
                        tache.getStatut())
        );
    }

    // CT-09
    @Test
    @DisplayName("Charger plusieurs tâches depuis un fichier TF1 Windows")
    void chargerPlusieursTaches() throws IOException {

        // Arrange
        Path fichier = dossierTemporaire.resolve("taches.tf1");

        String contenu = "TF1\r\n"
                + "1|VGVzdA==|NORMALE|2026-12-20|A_FAIRE\r\n"
                + "2|RGV1eA==|ELEVEE||TERMINEE\r\n";

        Files.writeString(
                fichier,
                contenu,
                StandardCharsets.UTF_8
        );

        // Act
        List<Tache> resultat = ChargementTaches.charger(fichier);

        // Assert
        assertEquals(2, resultat.size());

        Tache premiere = resultat.get(0);
        Tache deuxieme = resultat.get(1);

        assertAll(
                () -> assertEquals(1, premiere.getId()),
                () -> assertEquals("Test", premiere.getTitre()),
                () -> assertEquals(
                        Priorite.NORMALE,
                        premiere.getPriorite()),
                () -> assertEquals(
                        LocalDate.of(2026, 12, 20),
                        premiere.getEcheance()),
                () -> assertEquals(
                        Statut.A_FAIRE,
                        premiere.getStatut()),

                () -> assertEquals(2, deuxieme.getId()),
                () -> assertEquals("Deux", deuxieme.getTitre()),
                () -> assertEquals(
                        Priorite.ELEVEE,
                        deuxieme.getPriorite()),
                () -> assertNull(deuxieme.getEcheance()),
                () -> assertEquals(
                        Statut.TERMINEE,
                        deuxieme.getStatut())
        );
    }

    // CT-10
    @Test
    @DisplayName("Refuser une ligne vide à l'intérieur du fichier")
    void refuserLigneVideInterne() throws IOException {

        // Arrange
        Path fichier = dossierTemporaire.resolve("invalide.tf1");

        String contenu = "TF1\n"
                + "1|VGVzdA==|NORMALE||A_FAIRE\n"
                + "\n"
                + "2|RGV1eA==|ELEVEE||TERMINEE\n";

        Files.writeString(
                fichier,
                contenu,
                StandardCharsets.UTF_8
        );

        // Act et Assert
        assertThrows(
                IOException.class,
                () -> ChargementTaches.charger(fichier)
        );
    }

    // CT-11
    @Test
    @DisplayName("Refuser un fichier contenant des identifiants dupliqués")
    void refuserIdentifiantsDupliques() throws IOException {

        // Arrange
        Path fichier = dossierTemporaire.resolve("doublons.tf1");

        String contenu = "TF1\n"
                + "1|VGVzdA==|NORMALE||A_FAIRE\n"
                + "1|RGV1eA==|ELEVEE||TERMINEE\n";

        Files.writeString(
                fichier,
                contenu,
                StandardCharsets.UTF_8
        );

        // Act et Assert
        IOException erreur = assertThrows(
                IOException.class,
                () -> ChargementTaches.charger(fichier)
        );

        assertInstanceOf(
                IllegalArgumentException.class,
                erreur.getCause()
        );
    }

    // CT-12
    @Test
    @DisplayName("Refuser une ligne de données mal formée")
    void refuserLigneInvalide() throws IOException {

        // Arrange
        Path fichier = dossierTemporaire.resolve("invalide.tf1");

        Files.writeString(
                fichier,
                "TF1\n1|VGVzdA==\n",
                StandardCharsets.UTF_8
        );

        // Act et Assert
        IOException erreur = assertThrows(
                IOException.class,
                () -> ChargementTaches.charger(fichier)
        );

        assertInstanceOf(
                IllegalArgumentException.class,
                erreur.getCause()
        );
    }
}
