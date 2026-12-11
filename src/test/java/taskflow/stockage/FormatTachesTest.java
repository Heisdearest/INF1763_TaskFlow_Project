
package taskflow.stockage;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import taskflow.modele.Tache;
import taskflow.modele.Priorite;
import taskflow.modele.Statut;

import static org.junit.jupiter.api.Assertions.*;

class FormatTachesTest {

    private static final Priorite PRIORITE = Priorite.values()[0];
    private static final Statut STATUT = Statut.TERMINEE;

    // FT-01
    @Test
    @DisplayName("Encoder une tâche avec une échéance")
    void encoderTacheAvecEcheance() {

        // Arrange
        Tache tache = new Tache(
                1, "Test", PRIORITE,
                LocalDate.of(2026, 12, 20), STATUT);

        // Act
        String resultat = FormatTaches.encoder(tache);

        // Assert
        assertEquals(
                "1|VGVzdA==|" + PRIORITE
                        + "|2026-12-20|" + STATUT,
                resultat);
    }

    // FT-02
    @Test
    @DisplayName("Encoder une tâche sans échéance")
    void encoderTacheSansEcheance() {

        // Arrange
        Tache tache = new Tache(
                2, "Test", PRIORITE, null, STATUT);

        // Act
        String resultat = FormatTaches.encoder(tache);

        // Assert
        assertEquals(
                "2|VGVzdA==|" + PRIORITE + "||" + STATUT,
                resultat);
    }

    // FT-03
    @Test
    @DisplayName("Encoder correctement un titre avec des accents")
    void encoderTitreAvecAccents() {

        // Arrange
        String titre = "Préparer la réunion";

        Tache tache = new Tache(
                3, titre, PRIORITE, null, STATUT);

        // Act
        String resultat = FormatTaches.encoder(tache);
        String titreEncode = resultat.split("\\|", -1)[1];

        // Assert
        assertEquals(
                titre,
                new String(
                        Base64.getDecoder().decode(titreEncode),
                        StandardCharsets.UTF_8));
    }

    // FT-04
    @Test
    @DisplayName("Décoder une ligne de stockage valide")
    void decoderLigneValide() {

        // Arrange
        String ligne = "4|VGVzdA==|" + PRIORITE
                + "|2026-12-20|" + STATUT;

        // Act
        Tache resultat = FormatTaches.decoder(ligne);

        // Assert
        assertAll(
                () -> assertEquals(4, resultat.getId()),
                () -> assertEquals("Test", resultat.getTitre()),
                () -> assertEquals(PRIORITE, resultat.getPriorite()),
                () -> assertEquals(
                        LocalDate.of(2026, 12, 20),
                        resultat.getEcheance()),
                () -> assertEquals(STATUT, resultat.getStatut())
        );
    }

    // FT-05
    @Test
    @DisplayName("Décoder une tâche sans échéance")
    void decoderTacheSansEcheance() {

        // Arrange
        String ligne = "5|VGVzdA==|" + PRIORITE
                + "||" + STATUT;

        // Act
        Tache resultat = FormatTaches.decoder(ligne);

        // Assert
        assertAll(
                () -> assertEquals(5, resultat.getId()),
                () -> assertEquals("Test", resultat.getTitre()),
                () -> assertNull(resultat.getEcheance())
        );
    }

    // FT-06
    @Test
    @DisplayName("Conserver tous les attributs après encodage et décodage")
    void conserverAttributsApresConversion() {

        // Arrange
        Tache originale = new Tache(
                6,
                "Réviser | les tests",
                PRIORITE,
                LocalDate.of(2026, 12, 22),
                STATUT);

        // Act
        String ligne = FormatTaches.encoder(originale);
        Tache resultat = FormatTaches.decoder(ligne);

        // Assert
        assertAll(
                () -> assertEquals(
                        originale.getId(), resultat.getId()),
                () -> assertEquals(
                        originale.getTitre(), resultat.getTitre()),
                () -> assertEquals(
                        originale.getPriorite(), resultat.getPriorite()),
                () -> assertEquals(
                        originale.getEcheance(), resultat.getEcheance()),
                () -> assertEquals(
                        originale.getStatut(), resultat.getStatut())
        );
    }

    // FT-07
    @Test
    @DisplayName("Refuser une ligne contenant un nombre incorrect de champs")
    void refuserNombreChampsIncorrect() {

        // Arrange
        String ligne = "1|VGVzdA==";

        // Act et Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> FormatTaches.decoder(ligne));
    }

    // FT-08
    @Test
    @DisplayName("Refuser un identifiant non numérique")
    void refuserIdentifiantNonNumerique() {

        // Arrange
        String ligne = "abc|VGVzdA==|" + PRIORITE
                + "||" + STATUT;

        // Act et Assert
        assertThrows(
                NumberFormatException.class,
                () -> FormatTaches.decoder(ligne));
    }

    // FT-09
    @Test
    @DisplayName("Refuser un titre contenant un Base64 invalide")
    void refuserTitreBase64Invalide() {

        // Arrange
        String ligne = "1|%%%|" + PRIORITE
                + "||" + STATUT;

        // Act et Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> FormatTaches.decoder(ligne));
    }

    // FT-10
    @Test
    @DisplayName("Refuser un encodage Base64 non canonique")
    void refuserBase64NonCanonique() {

        // Arrange
        String ligne = "1|VGVzdA|" + PRIORITE
                + "||" + STATUT;

        // Act et Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> FormatTaches.decoder(ligne));
    }

    // FT-11
    @Test
    @DisplayName("Refuser une priorité inconnue")
    void refuserPrioriteInconnue() {

        // Arrange
        String ligne = "1|VGVzdA==|INCONNUE||" + STATUT;

        // Act et Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> FormatTaches.decoder(ligne));
    }

    // FT-12
    @Test
    @DisplayName("Refuser une date d'échéance invalide")
    void refuserDateInvalide() {

        // Arrange
        String ligne = "1|VGVzdA==|" + PRIORITE
                + "|2026-13-40|" + STATUT;

        // Act et Assert
        assertThrows(
                DateTimeParseException.class,
                () -> FormatTaches.decoder(ligne));
    }
}
