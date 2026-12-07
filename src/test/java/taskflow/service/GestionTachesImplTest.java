package taskflow.service;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import taskflow.modele.Tache;
import taskflow.modele.Priorite;
import taskflow.modele.Statut;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests unitaires de GestionTachesImpl")
class GestionTachesImplTest {

    private GestionTachesImpl gestion;

    @BeforeEach
    void initialiser() {
        gestion = new GestionTachesImpl();
    }

    @Test
    @DisplayName("Initialiser une liste vide")
    void initialiserListeVide() {

        assertTrue(gestion.obtenirToutesLesTaches().isEmpty());
    }

    @Test
    @DisplayName("Ajouter une tâche valide")
    void ajouterTacheValide() {

        // Arrange
        String titre = "Préparer le rapport";

        // Act
        gestion.ajouterTache(
                titre, Priorite.NORMALE, null
        );

        List<Tache> taches = gestion.obtenirToutesLesTaches();

        // Assert
        assertEquals(1, taches.size());

        Tache tache = taches.get(0);

        assertAll(
                () -> assertEquals(1, tache.getId()),
                () -> assertEquals(titre, tache.getTitre()),
                () -> assertEquals(
                        Priorite.NORMALE, tache.getPriorite()
                ),
                () -> assertEquals(
                        Statut.A_FAIRE, tache.getStatut()
                ),
                () -> assertNull(tache.getEcheance())
        );
    }

    @Test
    @DisplayName("Attribuer des identifiants uniques")
    void attribuerIdentifiantsUniques() {

        gestion.ajouterTache(
                "Première tâche", Priorite.NORMALE, null
        );

        gestion.ajouterTache(
                "Deuxième tâche", Priorite.BASSE, null
        );

        List<Tache> taches = gestion.obtenirToutesLesTaches();

        assertAll(
                () -> assertEquals(2, taches.size()),
                () -> assertEquals(1, taches.get(0).getId()),
                () -> assertEquals(2, taches.get(1).getId()),
                () -> assertNotEquals(
                        taches.get(0).getId(),
                        taches.get(1).getId()
                )
        );
    }

    @Test
    @DisplayName("Ajouter une tâche avec échéance")
    void ajouterTacheAvecEcheance() {

        LocalDate date = LocalDate.of(2027, 12, 15);

        gestion.ajouterTache(
                "Terminer le projet", Priorite.ELEVEE, date
        );

        Tache tache = gestion.obtenirToutesLesTaches().get(0);

        assertEquals(date, tache.getEcheance());
    }

    @Test
    @DisplayName("Consulter toutes les tâches")
    void consulterToutesLesTaches() {

        gestion.ajouterTache(
                "Tâche 1", Priorite.NORMALE, null
        );

        gestion.ajouterTache(
                "Tâche 2", Priorite.BASSE, null
        );

        gestion.ajouterTache(
                "Tâche 3", Priorite.ELEVEE, null
        );

        assertEquals(
                3, gestion.obtenirToutesLesTaches().size()
        );
    }

    @Test
    @DisplayName("Modifier la priorité d'une tâche")
    void modifierPriorite() {

        gestion.ajouterTache(
                "Préparer le rapport", Priorite.NORMALE, null
        );

        gestion.modifierPriorite(1, Priorite.ELEVEE);

        Tache tache = gestion.obtenirToutesLesTaches().get(0);

        assertEquals(Priorite.ELEVEE, tache.getPriorite());
    }

    @Test
    @DisplayName("Terminer une tâche")
    void terminerTache() {

        gestion.ajouterTache(
                "Préparer le rapport", Priorite.NORMALE, null
        );

        gestion.terminerTache(1);

        Tache tache = gestion.obtenirToutesLesTaches().get(0);

        assertEquals(Statut.TERMINEE, tache.getStatut());
    }

    @Test
    @DisplayName("Ajouter une échéance")
    void ajouterEcheance() {

        LocalDate date = LocalDate.of(2027, 12, 15);

        gestion.ajouterTache(
                "Préparer le rapport", Priorite.NORMALE, null
        );

        gestion.ajouterEcheance(1, date);

        Tache tache = gestion.obtenirToutesLesTaches().get(0);

        assertEquals(date, tache.getEcheance());
    }

    @Test
    @DisplayName("Modifier une échéance existante")
    void modifierEcheance() {

        LocalDate ancienneDate = LocalDate.of(2027, 12, 10);
        LocalDate nouvelleDate = LocalDate.of(2027, 12, 20);

        gestion.ajouterTache(
                "Préparer le rapport",
                Priorite.NORMALE,
                ancienneDate
        );

        gestion.modifierEcheance(1, nouvelleDate);

        Tache tache = gestion.obtenirToutesLesTaches().get(0);

        assertEquals(nouvelleDate, tache.getEcheance());
    }

    @Test
    @DisplayName("Supprimer une échéance")
    void supprimerEcheance() {

        gestion.ajouterTache(
                "Préparer le rapport",
                Priorite.NORMALE,
                LocalDate.of(2027, 12, 15)
        );

        gestion.supprimerEcheance(1);

        Tache tache = gestion.obtenirToutesLesTaches().get(0);

        assertNull(tache.getEcheance());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    @DisplayName("Refuser les titres invalides")
    void refuserTitreInvalide(String titre) {

        assertThrows(
                IllegalArgumentException.class,
                () -> gestion.ajouterTache(
                        titre, Priorite.NORMALE, null
                )
        );

        assertTrue(gestion.obtenirToutesLesTaches().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -10})
    @DisplayName("Refuser les identifiants invalides")
    void refuserIdentifiantInvalide(int id) {

        assertThrows(
                IllegalArgumentException.class,
                () -> gestion.terminerTache(id)
        );
    }

    @Test
    @DisplayName("Refuser un identifiant inexistant")
    void refuserIdentifiantInexistant() {

        assertThrows(
                IllegalArgumentException.class,
                () -> gestion.terminerTache(999)
        );
    }

    @Test
    @DisplayName("Remplacer les tâches existantes")
    void remplacerToutesLesTaches() {

        gestion.ajouterTache(
                "Ancienne tâche", Priorite.NORMALE, null
        );

        Tache nouvelleTache = new Tache(
                10,
                "Nouvelle tâche",
                Priorite.ELEVEE,
                null,
                Statut.A_FAIRE
        );

        gestion.remplacerToutes(List.of(nouvelleTache));

        List<Tache> taches = gestion.obtenirToutesLesTaches();

        assertAll(
                () -> assertEquals(1, taches.size()),
                () -> assertEquals(10, taches.get(0).getId()),
                () -> assertEquals(
                        "Nouvelle tâche", taches.get(0).getTitre()
                )
        );
    }

    @Test
    @DisplayName("Supprimer les espaces autour du titre")
    void nettoyerTitre() {

        gestion.ajouterTache(
                "   Préparer le rapport   ",
                Priorite.NORMALE,
                null
        );

        Tache tache = gestion.obtenirToutesLesTaches().get(0);

        assertEquals("Préparer le rapport", tache.getTitre());
    }

        @Test
    @DisplayName("Attribuer la priorité normale par défaut")
    void attribuerPrioriteParDefaut() {

        Tache resultat = gestion.ajouterTache(
                "Préparer le rapport", null, null
        );

        assertEquals(Priorite.NORMALE, resultat.getPriorite());
    }

    @Test
    @DisplayName("Trouver une tâche existante")
    void trouverTacheExistante() {

        Tache resultat = gestion.ajouterTache(
                "Préparer le rapport", Priorite.NORMALE, null
        );

        assertSame(
                resultat,
                gestion.trouverParId(resultat.getId())
        );
    }

    @Test
    @DisplayName("Refuser la recherche d'une tâche inexistante")
    void trouverTacheInexistante() {

        assertThrows(
                IllegalArgumentException.class,
                () -> gestion.trouverParId(999)
        );
    }

    @Test
    @DisplayName("Retourner false pour une tâche déjà terminée")
    void terminerTacheDejaTerminee() {

        gestion.ajouterTache(
                "Préparer le rapport", Priorite.NORMALE, null
        );

        assertTrue(gestion.terminerTache(1));

        assertFalse(gestion.terminerTache(1));

        assertEquals(
                Statut.TERMINEE,
                gestion.trouverParId(1).getStatut()
        );
    }

    @Test
    @DisplayName("Conserver une priorité identique")
    void conserverPrioriteIdentique() {

        gestion.ajouterTache(
                "Préparer le rapport", Priorite.NORMALE, null
        );

        assertDoesNotThrow(
                () -> gestion.modifierPriorite(1, Priorite.NORMALE)
        );

        assertEquals(
                Priorite.NORMALE,
                gestion.trouverParId(1).getPriorite()
        );
    }

    @Test
    @DisplayName("Refuser la modification avec une priorité nulle")
    void refuserPrioriteNulle() {

        gestion.ajouterTache(
                "Préparer le rapport", Priorite.NORMALE, null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> gestion.modifierPriorite(1, null)
        );

        assertEquals(
                Priorite.NORMALE,
                gestion.trouverParId(1).getPriorite()
        );
    }

    @Test
    @DisplayName("Refuser l'ajout d'une échéance nulle")
    void refuserAjoutDateNulle() {

        gestion.ajouterTache(
                "Préparer le rapport", Priorite.NORMALE, null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> gestion.ajouterEcheance(1, null)
        );
    }

    @Test
    @DisplayName("Refuser la modification avec une échéance nulle")
    void refuserModificationDateNulle() {

        gestion.ajouterTache(
                "Préparer le rapport",
                Priorite.NORMALE,
                LocalDate.of(2027, 12, 15)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> gestion.modifierEcheance(1, null)
        );
    }

    @Test
    @DisplayName("Retourner false si aucune échéance n'existe")
    void supprimerDateInexistante() {

        gestion.ajouterTache(
                "Préparer le rapport", Priorite.NORMALE, null
        );

        assertFalse(gestion.supprimerEcheance(1));
    }

    @Test
    @DisplayName("Refuser une liste de remplacement nulle")
    void refuserListeNulle() {

        assertThrows(
                IllegalArgumentException.class,
                () -> gestion.remplacerToutes(null)
        );
    }

    @Test
    @DisplayName("Refuser une liste contenant une tâche nulle")
    void refuserTacheNulle() {

        List<Tache> liste =
                java.util.Arrays.asList((Tache) null);

        assertThrows(
                IllegalArgumentException.class,
                () -> gestion.remplacerToutes(liste)
        );
    }

    @Test
    @DisplayName("Refuser les identifiants dupliqués")
    void refuserIdentifiantsDupliques() {

        Tache ancienne = gestion.ajouterTache(
                "Ancienne tâche", Priorite.NORMALE, null
        );

        Tache premiere = new Tache(
                5, "Première tâche",
                Priorite.NORMALE, null, Statut.A_FAIRE
        );

        Tache deuxieme = new Tache(
                5, "Deuxième tâche",
                Priorite.BASSE, null, Statut.A_FAIRE
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> gestion.remplacerToutes(
                        List.of(premiere, deuxieme)
                )
        );

        assertEquals(1, gestion.obtenirToutesLesTaches().size());
        assertSame(ancienne, gestion.trouverParId(1));
    }

    @Test
    @DisplayName("Générer un identifiant après le chargement")
    void genererIdentifiantApresChargement() {

        Tache existante = new Tache(
                10, "Tâche chargée",
                Priorite.NORMALE, null, Statut.A_FAIRE
        );

        gestion.remplacerToutes(List.of(existante));

        Tache nouvelle = gestion.ajouterTache(
                "Nouvelle tâche", Priorite.NORMALE, null
        );

        assertEquals(11, nouvelle.getId());
    }

    @Test
    @DisplayName("Refuser le chargement d'un identifiant maximal")
    void refuserIdentifiantMaximal() {

        Tache existante = new Tache(
                Integer.MAX_VALUE,
                "Tâche limite",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> gestion.remplacerToutes(List.of(existante))
        );
    }

    @Test
    @DisplayName("Refuser l'ajout lorsque les identifiants sont épuisés")
    void refuserAjoutIdentifiantsEpuises() {

        Tache existante = new Tache(
                Integer.MAX_VALUE - 1,
                "Tâche limite",
                Priorite.NORMALE,
                null,
                Statut.A_FAIRE
        );

        gestion.remplacerToutes(List.of(existante));

        assertThrows(
                IllegalStateException.class,
                () -> gestion.ajouterTache(
                        "Nouvelle tâche", Priorite.NORMALE, null
                )
        );

        assertEquals(1, gestion.obtenirToutesLesTaches().size());
    }

    @Test
    @DisplayName("Réinitialiser les tâches avec une liste vide")
    void remplacerParListeVide() {

        gestion.ajouterTache(
                "Ancienne tâche", Priorite.NORMALE, null
        );

        gestion.remplacerToutes(List.of());

        assertTrue(gestion.obtenirToutesLesTaches().isEmpty());

        Tache nouvelle = gestion.ajouterTache(
                "Nouvelle tâche", Priorite.NORMALE, null
        );

        assertEquals(1, nouvelle.getId());
    }

    @Test
    @DisplayName("Empêcher la modification de la structure de la liste")
    void protegerListeTaches() {

        gestion.ajouterTache(
                "Préparer le rapport", Priorite.NORMALE, null
        );

        List<Tache> liste = gestion.obtenirToutesLesTaches();

        assertThrows(
                UnsupportedOperationException.class,
                () -> liste.clear()
        );

        assertEquals(1, gestion.obtenirToutesLesTaches().size());
    }
}
