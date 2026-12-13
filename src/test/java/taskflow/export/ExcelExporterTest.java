
package taskflow.export;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import taskflow.modele.Tache;
import taskflow.modele.Priorite;
import taskflow.modele.Statut;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests automatisés de l'export Excel")
class ExcelExporterTest {

    @TempDir
    Path dossierTemporaire;

    private ExcelExporter exporter;

    @BeforeEach
    void initialiser() {
        exporter = new ExcelExporter();
    }

    // EX-01
    @Test
    @DisplayName("Exporter plusieurs tâches avec toutes leurs informations")
    void exporterPlusieursTaches() throws IOException {

        // Arrange
        File destination = dossierTemporaire
                .resolve("taches.xlsx").toFile();

        Tache premiere = new Tache(
                1,
                "Préparer le rapport",
                Priorite.NORMALE,
                LocalDate.of(2026, 12, 20),
                Statut.A_FAIRE
        );

        Tache deuxieme = new Tache(
                2,
                "Réviser les tests",
                Priorite.ELEVEE,
                null,
                Statut.TERMINEE
        );

        // Act
        File resultat = exporter.exporter(
                List.of(premiere, deuxieme),
                destination
        );

        // Assert
        assertTrue(resultat.isFile());

        assertEquals(
                destination.toPath().toAbsolutePath().normalize(),
                resultat.toPath()
        );

        try (Workbook classeur =
                     WorkbookFactory.create(resultat)) {

            Sheet feuille = classeur.getSheet("Tâches");

            assertNotNull(feuille);
            assertEquals(3, feuille.getPhysicalNumberOfRows());

            Row entete = feuille.getRow(0);
            Row ligne1 = feuille.getRow(1);
            Row ligne2 = feuille.getRow(2);

            assertAll(
                    () -> assertEquals(
                            "Identifiant",
                            entete.getCell(0).getStringCellValue()),

                    () -> assertEquals(
                            "Titre",
                            entete.getCell(1).getStringCellValue()),

                    () -> assertEquals(
                            "Priorité",
                            entete.getCell(2).getStringCellValue()),

                    () -> assertEquals(
                            "Échéance",
                            entete.getCell(3).getStringCellValue()),

                    () -> assertEquals(
                            "Statut",
                            entete.getCell(4).getStringCellValue()),

                    () -> assertTrue(
                            classeur.getFontAt(
                                    entete.getCell(0)
                                            .getCellStyle()
                                            .getFontIndex()
                            ).getBold()),

                    () -> assertEquals(
                            "1",
                            ligne1.getCell(0).getStringCellValue()),

                    () -> assertEquals(
                            "Préparer le rapport",
                            ligne1.getCell(1).getStringCellValue()),

                    () -> assertEquals(
                            "NORMALE",
                            ligne1.getCell(2).getStringCellValue()),

                    () -> assertEquals(
                            "2026-12-20",
                            ligne1.getCell(3).getStringCellValue()),

                    () -> assertEquals(
                            "A_FAIRE",
                            ligne1.getCell(4).getStringCellValue()),

                    () -> assertEquals(
                            "2",
                            ligne2.getCell(0).getStringCellValue()),

                    () -> assertEquals(
                            "Réviser les tests",
                            ligne2.getCell(1).getStringCellValue()),

                    () -> assertEquals(
                            "ELEVEE",
                            ligne2.getCell(2).getStringCellValue()),

                    () -> assertNull(ligne2.getCell(3)),

                    () -> assertEquals(
                            "TERMINEE",
                            ligne2.getCell(4).getStringCellValue())
            );
        }
    }

    // EX-02
    @Test
    @DisplayName("Exporter une liste vide avec uniquement les en-têtes")
    void exporterListeVide() throws IOException {

        // Arrange
        File destination = dossierTemporaire
                .resolve("vide.xlsx").toFile();

        // Act
        File resultat = exporter.exporter(
                List.of(), destination);

        // Assert
        assertTrue(resultat.isFile());

        try (Workbook classeur =
                     WorkbookFactory.create(resultat)) {

            Sheet feuille = classeur.getSheet("Tâches");

            assertNotNull(feuille);

            assertAll(
                    () -> assertEquals(
                            1, feuille.getPhysicalNumberOfRows()),

                    () -> assertEquals(
                            5, feuille.getRow(0)
                                    .getPhysicalNumberOfCells()),

                    () -> assertNull(feuille.getRow(1))
            );
        }
    }

    // EX-03
    @Test
    @DisplayName("Ajouter automatiquement l'extension xlsx")
    void ajouterExtensionExcel() throws IOException {

        // Arrange
        File destination = dossierTemporaire
                .resolve("rapport").toFile();

        // Act
        File resultat = exporter.exporter(
                List.of(), destination);

        // Assert
        assertAll(
                () -> assertEquals(
                        "rapport.xlsx", resultat.getName()),

                () -> assertTrue(resultat.isFile()),

                () -> assertFalse(destination.exists())
        );
    }

    // EX-04
    @Test
    @DisplayName("Conserver une extension XLSX en majuscules")
    void conserverExtensionMajuscule() throws IOException {

        // Arrange
        File destination = dossierTemporaire
                .resolve("rapport.XLSX").toFile();

        // Act
        File resultat = exporter.exporter(
                List.of(), destination);

        // Assert
        assertAll(
                () -> assertEquals(
                        "rapport.XLSX", resultat.getName()),

                () -> assertTrue(resultat.isFile())
        );
    }

    // EX-05
    @Test
    @DisplayName("Refuser une liste de tâches nulle")
    void refuserListeNulle() {

        // Arrange
        File destination = dossierTemporaire
                .resolve("rapport.xlsx").toFile();

        // Act et Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> exporter.exporter(null, destination)
        );

        assertFalse(destination.exists());
    }

    // EX-06
    @Test
    @DisplayName("Refuser une destination nulle")
    void refuserDestinationNulle() {

        // Arrange
        List<Tache> taches = List.of();

        // Act et Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> exporter.exporter(taches, null)
        );
    }

    // EX-07
    @Test
    @DisplayName("Refuser une destination vide")
    void refuserDestinationVide() {

        // Arrange
        File destination = new File("");

        // Act et Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> exporter.exporter(
                        List.of(), destination)
        );
    }

    // EX-08
    @Test
    @DisplayName("Refuser un dossier de destination inexistant")
    void refuserDossierInexistant() {

        // Arrange
        Path dossier = dossierTemporaire.resolve("absent");

        File destination = dossier
                .resolve("rapport.xlsx").toFile();

        // Act et Assert
        assertThrows(
                IOException.class,
                () -> exporter.exporter(
                        List.of(), destination)
        );

        assertFalse(Files.exists(dossier));
    }

    // EX-09
    @Test
    @DisplayName("Refuser un fichier utilisé comme dossier parent")
    void refuserParentInvalide() throws IOException {

        // Arrange
        Path fichier = dossierTemporaire
                .resolve("parent.txt");

        Files.writeString(fichier, "Contenu original");

        File destination = fichier
                .resolve("rapport.xlsx").toFile();

        // Act et Assert
        assertThrows(
                IOException.class,
                () -> exporter.exporter(
                        List.of(), destination)
        );

        assertEquals(
                "Contenu original",
                Files.readString(fichier)
        );
    }

    // EX-10
    @Test
    @DisplayName("Refuser une destination correspondant à un dossier")
    void refuserDestinationDossier() throws IOException {

        // Arrange
        Path dossier = dossierTemporaire
                .resolve("rapport.xlsx");

        Files.createDirectory(dossier);

        // Act et Assert
        assertThrows(
                IOException.class,
                () -> exporter.exporter(
                        List.of(), dossier.toFile())
        );

        assertTrue(Files.isDirectory(dossier));
    }

    // EX-11
    @Test
    @DisplayName("Remplacer un ancien classeur par les nouvelles données")
    void remplacerClasseurExistant() throws IOException {

        // Arrange
        File destination = dossierTemporaire
                .resolve("rapport.xlsx").toFile();

        Tache ancienne = new Tache(
                1,
                "Ancienne tâche",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        Tache nouvelle = new Tache(
                2,
                "Nouvelle tâche",
                Priorite.ELEVEE,
                null,
                Statut.TERMINEE
        );

        exporter.exporter(
                List.of(ancienne), destination);

        // Act
        File resultat = exporter.exporter(
                List.of(nouvelle), destination);

        // Assert
        try (Workbook classeur =
                     WorkbookFactory.create(resultat)) {

            Sheet feuille = classeur.getSheet("Tâches");

            assertNotNull(feuille);

            Row ligne = feuille.getRow(1);

            assertAll(
                    () -> assertEquals(
                            2, feuille.getPhysicalNumberOfRows()),

                    () -> assertEquals(
                            "2",
                            ligne.getCell(0).getStringCellValue()),

                    () -> assertEquals(
                            "Nouvelle tâche",
                            ligne.getCell(1).getStringCellValue()),

                    () -> assertEquals(
                            "TERMINEE",
                            ligne.getCell(4).getStringCellValue())
            );
        }
    }

    // EX-12
    @Test
    @DisplayName("Préserver l'ancien fichier et nettoyer le fichier temporaire en cas d'échec")
    void nettoyerApresErreurExport() throws IOException {

        // Arrange
        Path destination = dossierTemporaire
                .resolve("rapport.xlsx");

        Tache tache = new Tache(
                1,
                "Tâche valide",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        exporter.exporter(
                List.of(tache), destination.toFile());

        byte[] contenuAvant =
                Files.readAllBytes(destination);

        List<Tache> tachesInvalides =
                Arrays.asList(tache, null);

        // Act et Assert
        assertThrows(
                NullPointerException.class,
                () -> exporter.exporter(
                        tachesInvalides,
                        destination.toFile())
        );

        assertArrayEquals(
                contenuAvant,
                Files.readAllBytes(destination),
                "L'ancien classeur doit rester intact."
        );

        try (var fichiers = Files.list(dossierTemporaire)) {

            assertFalse(
                    fichiers.anyMatch(
                            chemin -> chemin.getFileName()
                                    .toString().endsWith(".tmp")),
                    "Aucun fichier temporaire ne doit subsister."
            );
        }
    }
}
