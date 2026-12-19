package taskflow.modele;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests unitaires de la classe Tache")
class TacheTest {

    private Tache tache;

    @BeforeEach
    void initialiser() {
        tache = new Tache(
                1,
                "Préparer le rapport",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );
    }

    @Test
    @DisplayName("Créer une tâche valide sans échéance")
    void creerTacheSansEcheance() {

        assertAll(
                () -> assertEquals(1, tache.getId()),
                () -> assertEquals(
                        "Préparer le rapport",
                        tache.getTitre()
                ),
                () -> assertEquals(
                        Priorite.NORMALE,
                        tache.getPriorite()
                ),
                () -> assertNull(tache.getEcheance()),
                () -> assertEquals(
                        Statut.A_FAIRE,
                        tache.getStatut()
                )
        );
    }

    @Test
    @DisplayName("Créer une tâche avec une échéance")
    void creerTacheAvecEcheance() {

        // Arrange
        LocalDate echeance = LocalDate.of(2027, 12, 15);

        // Act
        Tache resultat = new Tache(
                2,
                "Terminer le projet",
                Priorite.ELEVEE,
                echeance,
                Statut.A_FAIRE
        );

        // Assert
        assertAll(
                () -> assertEquals(2, resultat.getId()),
                () -> assertEquals(
                        echeance,
                        resultat.getEcheance()
                ),
                () -> assertEquals(
                        Priorite.ELEVEE,
                        resultat.getPriorite()
                )
        );
    }

    @Test
    @DisplayName("Créer une tâche terminée")
    void creerTacheTerminee() {

        Tache resultat = new Tache(
                3,
                "Réviser le cours",
                Priorite.BASSE,
                null,
                Statut.TERMINEE
        );

        assertEquals(
                Statut.TERMINEE,
                resultat.getStatut()
        );
    }

    @Test
    @DisplayName("Accepter l'identifiant minimum égal à 1")
    void accepterIdentifiantMinimum() {

        assertEquals(1, tache.getId());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -10})
    @DisplayName("Refuser les identifiants invalides")
    void refuserIdentifiantInvalide(int id) {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Tache(
                        id,
                        "Tâche invalide",
                        Priorite.NORMALE,
                        null,
                        Statut.A_FAIRE
                )
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    @DisplayName("Refuser les titres invalides")
    void refuserTitreInvalide(String titre) {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Tache(
                        1,
                        titre,
                        Priorite.NORMALE,
                        null,
                        Statut.A_FAIRE
                )
        );
    }

    @Test
    @DisplayName("Refuser une priorité nulle")
    void refuserPrioriteNulle() {

        assertThrows(
                NullPointerException.class,
                () -> new Tache(
                        1,
                        "Préparer le rapport",
                        null,
                        null,
                        Statut.A_FAIRE
                )
        );
    }

    @Test
    @DisplayName("Refuser un statut nul")
    void refuserStatutNul() {

        assertThrows(
                NullPointerException.class,
                () -> new Tache(
                        1,
                        "Préparer le rapport",
                        Priorite.NORMALE,
                        null,
                        null
                )
        );
    }

    @Test
    @DisplayName("Supprimer les espaces autour du titre")
    void supprimerEspacesTitre() {

        Tache resultat = new Tache(
                1,
                "   Préparer le rapport   ",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        assertEquals(
                "Préparer le rapport",
                resultat.getTitre()
        );
    }

    @ParameterizedTest
    @EnumSource(Priorite.class)
    @DisplayName("Accepter toutes les priorités")
    void accepterToutesLesPriorites(Priorite priorite) {

        Tache resultat = new Tache(
                1,
                "Préparer le rapport",
                priorite,
                null,
                Statut.A_FAIRE
        );

        assertEquals(
                priorite,
                resultat.getPriorite()
        );
    }

    @Test
    @DisplayName("Refuser l'ajout d'une échéance nulle")
    void refuserAjoutEcheanceNulle() {

        assertThrows(
                IllegalArgumentException.class,
                () -> tache.ajouterEcheance(null)
        );

        assertNull(tache.getEcheance());
    }

    @Test
    @DisplayName("Refuser l'ajout d'une échéance déjà existante")
    void refuserAjoutEcheanceExistante() {

        LocalDate date = LocalDate.of(2027, 12, 10);

        tache.ajouterEcheance(date);

        assertThrows(
                IllegalStateException.class,
                () -> tache.ajouterEcheance(date.plusDays(5))
        );

        assertEquals(date, tache.getEcheance());
    }

    @Test
    @DisplayName("Refuser la modification avec une date nulle")
    void refuserModificationEcheanceNulle() {

        LocalDate date = LocalDate.of(2027, 12, 10);

        tache.ajouterEcheance(date);

        assertThrows(
                IllegalArgumentException.class,
                () -> tache.modifierEcheance(null)
        );

        assertEquals(date, tache.getEcheance());
    }

    @Test
    @DisplayName("Refuser la modification d'une échéance inexistante")
    void refuserModificationEcheanceInexistante() {

        assertThrows(
                IllegalStateException.class,
                () -> tache.modifierEcheance(
                        LocalDate.of(2027, 12, 15)
                )
        );

        assertNull(tache.getEcheance());
    }

    @Test
    @DisplayName("Conserver une échéance lorsque la date est identique")
    void conserverEcheanceIdentique() {

        LocalDate date = LocalDate.of(2027, 12, 15);

        tache.ajouterEcheance(date);

        assertDoesNotThrow(
                () -> tache.modifierEcheance(date)
        );

        assertEquals(date, tache.getEcheance());
    }

    @Test
    @DisplayName("Retourner false si aucune échéance ne peut être supprimée")
    void supprimerEcheanceInexistante() {

        assertFalse(tache.supprimerEcheance());

        assertNull(tache.getEcheance());
    }

    @Test
    @DisplayName("Supprimer une échéance existante")
    void supprimerEcheanceExistante() {

        tache.ajouterEcheance(
                LocalDate.of(2027, 12, 15)
        );

        assertTrue(tache.supprimerEcheance());

        assertNull(tache.getEcheance());
    }

    @Test
    @DisplayName("Modifier directement une échéance")
    void modifierDirectementEcheance() {

        LocalDate date = LocalDate.of(2027, 12, 20);

        tache.setEcheance(date);

        assertEquals(date, tache.getEcheance());

        tache.setEcheance(null);

        assertNull(tache.getEcheance());
    }

    @Test
    @DisplayName("Refuser une priorité nulle lors de la modification")
    void refuserModificationPrioriteNulle() {

        assertThrows(
                NullPointerException.class,
                () -> tache.setPriorite(null)
        );

        assertEquals(
                Priorite.NORMALE,
                tache.getPriorite()
        );
    }
}