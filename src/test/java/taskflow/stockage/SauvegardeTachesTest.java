package taskflow.stockage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Arrays;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import taskflow.modele.Tache;
import taskflow.modele.Priorite;
import taskflow.modele.Statut;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests de régression de SauvegardeTaches")
class SauvegardeTachesTest {

    @TempDir
    Path dossierTemporaire;

    @Test
    @DisplayName("Refuser la sauvegarde des identifiants dupliqués")
    void refuserSauvegardeIdentifiantsDupliques() {

        // Arrange
        Path fichier = dossierTemporaire.resolve("taches.tf1");

        Tache premiere = new Tache(
                1,
                "Préparer le rapport",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        Tache deuxieme = new Tache(
                1,
                "Terminer le projet",
                Priorite.ELEVEE,
                null,
                Statut.A_FAIRE
        );

        List<Tache> taches = List.of(premiere, deuxieme);

        // Act et Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> SauvegardeTaches.sauvegarder(fichier, taches)
        );

        assertFalse(
                Files.exists(fichier),
                "Aucun fichier invalide ne doit être créé."
        );
    }

    @Test
    @DisplayName("Préserver la sauvegarde précédente en cas de doublon")
    void preserverSauvegardeExistante() throws Exception {

        // Arrange
        Path fichier = dossierTemporaire.resolve("taches.tf1");

        Tache ancienne = new Tache(
                1,
                "Ancienne tâche valide",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        SauvegardeTaches.sauvegarder(
                fichier,
                List.of(ancienne)
        );

        byte[] contenuAvant = Files.readAllBytes(fichier);

        Tache premiere = new Tache(
                2,
                "Première tâche",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        Tache deuxieme = new Tache(
                2,
                "Deuxième tâche",
                Priorite.ELEVEE,
                null,
                Statut.A_FAIRE
        );

        // Act et Assert
        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> SauvegardeTaches.sauvegarder(
                                fichier,
                                List.of(premiere, deuxieme)
                        )
                ),

                () -> assertArrayEquals(
                        contenuAvant,
                        Files.readAllBytes(fichier),
                        "La sauvegarde précédente doit rester intacte."
                )
        );
    }
  
// ST-03
@Test
@DisplayName("Sauvegarder une tâche au format TF1")
void sauvegarderUneTache() throws IOException {

    // Arrange
    Path fichier = dossierTemporaire
            .resolve("data")
            .resolve("taches.tf1");

    Tache tache = new Tache(
            1,
            "Test",
            Priorite.NORMALE,
            LocalDate.of(2026, 12, 20),
            Statut.A_FAIRE
    );

    // Act
    SauvegardeTaches.sauvegarder(
            fichier, List.of(tache));

    List<String> lignes = Files.readAllLines(fichier);

    // Assert
    assertAll(
            () -> assertTrue(Files.isRegularFile(fichier)),
            () -> assertEquals(2, lignes.size()),
            () -> assertEquals("TF1", lignes.get(0)),
            () -> assertEquals(
                    "1|VGVzdA==|NORMALE|2026-12-20|A_FAIRE",
                    lignes.get(1))
    );
}


// ST-04
@Test
@DisplayName("Sauvegarder et recharger plusieurs tâches sans perte de données")
void sauvegarderEtRechargerPlusieursTaches() throws IOException {

    // Arrange
    Path fichier = dossierTemporaire.resolve("taches.tf1");

    Tache premiere = new Tache(
            1,
            "Préparer la réunion",
            Priorite.NORMALE,
            LocalDate.of(2026, 12, 20),
            Statut.A_FAIRE
    );

    Tache deuxieme = new Tache(
            2,
            "Réviser | les tests",
            Priorite.ELEVEE,
            null,
            Statut.TERMINEE
    );

    List<Tache> originales = List.of(premiere, deuxieme);

    // Act
    SauvegardeTaches.sauvegarder(fichier, originales);

    List<Tache> rechargees =
            ChargementTaches.charger(fichier);

    // Assert
    assertEquals(originales.size(), rechargees.size());

    for (int i = 0; i < originales.size(); i++) {

        Tache originale = originales.get(i);
        Tache rechargee = rechargees.get(i);

        assertAll(
                () -> assertEquals(
                        originale.getId(),
                        rechargee.getId()),

                () -> assertEquals(
                        originale.getTitre(),
                        rechargee.getTitre()),

                () -> assertEquals(
                        originale.getPriorite(),
                        rechargee.getPriorite()),

                () -> assertEquals(
                        originale.getEcheance(),
                        rechargee.getEcheance()),

                () -> assertEquals(
                        originale.getStatut(),
                        rechargee.getStatut())
        );
    }
}


// ST-05
@Test
@DisplayName("Sauvegarder une liste vide avec uniquement l'en-tête TF1")
void sauvegarderListeVide() throws IOException {

    // Arrange
    Path fichier = dossierTemporaire.resolve("vide.tf1");

    List<Tache> taches = List.of();

    // Act
    SauvegardeTaches.sauvegarder(fichier, taches);

    List<String> lignes = Files.readAllLines(fichier);

    // Assert
    assertAll(
            () -> assertTrue(Files.exists(fichier)),
            () -> assertEquals(List.of("TF1"), lignes),
            () -> assertTrue(
                    ChargementTaches.charger(fichier).isEmpty())
    );
}


// ST-06
@Test
@DisplayName("Refuser une liste contenant une tâche nulle")
void refuserTacheNulle() {

    // Arrange
    Path fichier = dossierTemporaire.resolve("taches.tf1");

    Tache tache = new Tache(
            1,
            "Tâche valide",
            Priorite.NORMALE,
            null,
            Statut.A_FAIRE
    );

    List<Tache> taches = Arrays.asList(tache, null);

    // Act et Assert
    assertThrows(
            IllegalArgumentException.class,
            () -> SauvegardeTaches.sauvegarder(fichier, taches)
    );

    assertFalse(Files.exists(fichier));
}


// ST-07
@Test
@DisplayName("Refuser un chemin ou une liste de tâches nuls")
void refuserParametresNuls() {

    // Arrange
    Path fichier = dossierTemporaire.resolve("taches.tf1");

    // Act et Assert
    assertAll(
            () -> assertThrows(
                    NullPointerException.class,
                    () -> SauvegardeTaches.sauvegarder(
                            null, List.of())),

            () -> assertThrows(
                    NullPointerException.class,
                    () -> SauvegardeTaches.sauvegarder(
                            fichier, null))
    );
}


// ST-08
@Test
@DisplayName("Signaler une erreur lorsque le dossier de sauvegarde est invalide")
void signalerErreurDossierInvalide() throws IOException {

    // Arrange
    Path fauxDossier =
            dossierTemporaire.resolve("fichier.txt");

    Files.writeString(fauxDossier, "Contenu original");

    Path destination = fauxDossier.resolve("taches.tf1");

    Tache tache = new Tache(
            1,
            "Test sauvegarde",
            Priorite.NORMALE,
            null,
            Statut.A_FAIRE
    );

    // Act et Assert
    assertThrows(
            IOException.class,
            () -> SauvegardeTaches.sauvegarder(
                    destination, List.of(tache))
    );

    assertEquals(
            "Contenu original",
            Files.readString(fauxDossier)
    );
}


// ST-09
@Test
@DisplayName("Remplacer une sauvegarde existante par les nouvelles données")
void remplacerSauvegardeExistante() throws IOException {

    // Arrange
    Path fichier = dossierTemporaire.resolve("taches.tf1");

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

    SauvegardeTaches.sauvegarder(
            fichier, List.of(ancienne));

    // Act
    SauvegardeTaches.sauvegarder(
            fichier, List.of(nouvelle));

    List<Tache> resultat =
            ChargementTaches.charger(fichier);

    // Assert
    assertEquals(1, resultat.size());

    assertAll(
            () -> assertEquals(2, resultat.get(0).getId()),
            () -> assertEquals(
                    "Nouvelle tâche",
                    resultat.get(0).getTitre()),
            () -> assertEquals(
                    Statut.TERMINEE,
                    resultat.get(0).getStatut())
    );
}


// ST-10
@Test
@DisplayName("Supprimer le fichier temporaire après un échec de sauvegarde")
void nettoyerFichierTemporaireApresErreur() throws IOException {

    // Arrange
    Path destination =
            dossierTemporaire.resolve("taches.tf1");

    Files.createDirectory(destination);

    Path fichierExistant =
            destination.resolve("protection.txt");

    Files.writeString(fichierExistant, "À conserver");

    Tache tache = new Tache(
            1,
            "Test erreur",
            Priorite.NORMALE,
            null,
            Statut.A_FAIRE
    );

    // Act et Assert
    assertThrows(
            IOException.class,
            () -> SauvegardeTaches.sauvegarder(
                    destination, List.of(tache))
    );

    assertEquals(
            "À conserver",
            Files.readString(fichierExistant)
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