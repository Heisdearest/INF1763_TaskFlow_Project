package taskflow.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests unitaires de ValidateurTaches")
class ValidateurTachesTest {

    @ParameterizedTest
    @ValueSource(ints = {1, 149, 150})
    @DisplayName("Accepter les titres de longueur valide")
    void accepterLongueurValide(int longueur) {

        // Arrange
        String titre = "A".repeat(longueur);

        // Act
        String resultat = ValidateurTaches.validerTitre(titre);

        // Assert
        assertAll(
                () -> assertEquals(titre, resultat),
                () -> assertEquals(longueur, resultat.length())
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {151, 200, 500})
    @DisplayName("Refuser les titres dépassant 150 caractères")
    void refuserTitreTropLong(int longueur) {

        String titre = "A".repeat(longueur);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ValidateurTaches.validerTitre(titre)
        );

        assertEquals(
                "Le titre ne doit pas dépasser 150 caractères.",
                exception.getMessage()
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    @DisplayName("Refuser les titres nuls ou vides")
    void refuserTitreInvalide(String titre) {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ValidateurTaches.validerTitre(titre)
        );

        assertEquals(
                "Le titre de la tâche est obligatoire.",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Supprimer les espaces autour du titre")
    void nettoyerTitre() {

        String resultat = ValidateurTaches.validerTitre(
                "   Préparer le rapport   "
        );

        assertEquals("Préparer le rapport", resultat);
    }

    @Test
    @DisplayName("Vérifier la longueur après nettoyage du titre")
    void verifierLongueurApresNettoyage() {

        String titre = "A".repeat(150);

        String resultat = ValidateurTaches.validerTitre(
                "   " + titre + "   "
        );

        assertEquals(titre, resultat);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 100, Integer.MAX_VALUE})
    @DisplayName("Accepter les identifiants positifs")
    void accepterIdentifiantValide(int id) {

        assertDoesNotThrow(
                () -> ValidateurTaches.validerIdentifiant(id)
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100, Integer.MIN_VALUE})
    @DisplayName("Refuser les identifiants invalides")
    void refuserIdentifiantInvalide(int id) {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ValidateurTaches.validerIdentifiant(id)
        );

        assertEquals(
                "L'identifiant doit être un entier positif.",
                exception.getMessage()
        );
    }
}