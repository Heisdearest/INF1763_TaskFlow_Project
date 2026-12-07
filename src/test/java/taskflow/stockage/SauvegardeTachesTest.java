package taskflow.stockage;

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
}