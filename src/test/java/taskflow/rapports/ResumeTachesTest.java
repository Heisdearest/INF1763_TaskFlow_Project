package taskflow.rapports;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import taskflow.modele.Priorite;
import taskflow.modele.Statut;
import taskflow.modele.Tache;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests du résumé des tâches (TF-18)")
class ResumeTachesTest {

    private static final LocalDate AUJOURDHUI =
        LocalDate.of(2026, 12, 18);

    private static Tache tache(
        int id,
        LocalDate echeance,
        Statut statut
    ) {
        return new Tache(
            id, "Tâche " + id, Priorite.NORMALE, echeance, statut
        );
    }

    @Test
    void calculerResumeNormal() {

        ResumeTaches resume = ResumeTaches.calculer(
            List.of(
                tache(1, null, Statut.A_FAIRE),
                tache(2, AUJOURDHUI.plusDays(3), Statut.A_FAIRE),
                tache(3, null, Statut.TERMINEE)
            ),
            AUJOURDHUI
        );

        assertEquals(2, resume.getNombreAFaire());
        assertEquals(1, resume.getNombreTerminees());
        assertEquals(0, resume.getNombreEnRetard());
        assertEquals(3, resume.getNombreTotal());
        assertFalse(resume.estVide());
    }

    @Test
    void calculerResumeListeVide() {

        ResumeTaches resume =
            ResumeTaches.calculer(List.of(), AUJOURDHUI);

        assertEquals(0, resume.getNombreAFaire());
        assertEquals(0, resume.getNombreTerminees());
        assertEquals(0, resume.getNombreEnRetard());
        assertEquals(0, resume.getNombreTotal());
        assertTrue(resume.estVide());
    }

    @Test
    void compterTachesEnRetard() {

        ResumeTaches resume = ResumeTaches.calculer(
            List.of(
                // À faire, échéance dépassée : en retard
                tache(1, AUJOURDHUI.minusDays(1), Statut.A_FAIRE),
                tache(2, AUJOURDHUI.minusYears(1), Statut.A_FAIRE),
                // Échéance aujourd'hui : pas encore en retard
                tache(3, AUJOURDHUI, Statut.A_FAIRE),
                // Terminée : jamais en retard
                tache(4, AUJOURDHUI.minusDays(5), Statut.TERMINEE),
                // Sans échéance : jamais en retard
                tache(5, null, Statut.A_FAIRE)
            ),
            AUJOURDHUI
        );

        assertEquals(2, resume.getNombreEnRetard());
        assertEquals(4, resume.getNombreAFaire());
        assertEquals(1, resume.getNombreTerminees());
    }

    @Test
    void neModifiePasLesTaches() {

        Tache enRetard =
            tache(1, AUJOURDHUI.minusDays(2), Statut.A_FAIRE);
        Tache terminee =
            tache(2, null, Statut.TERMINEE);

        ResumeTaches.calculer(List.of(enRetard, terminee), AUJOURDHUI);

        assertEquals(Statut.A_FAIRE, enRetard.getStatut());
        assertEquals(AUJOURDHUI.minusDays(2), enRetard.getEcheance());
        assertEquals(Statut.TERMINEE, terminee.getStatut());
        assertNull(terminee.getEcheance());
    }

    @Test
    void produireJson() {

        ResumeTaches resume = ResumeTaches.calculer(
            List.of(
                tache(1, AUJOURDHUI.minusDays(1), Statut.A_FAIRE),
                tache(2, null, Statut.TERMINEE)
            ),
            AUJOURDHUI
        );

        assertEquals(
            List.of(
                "{",
                "    \"aFaire\": 1,",
                "    \"terminees\": 1,",
                "    \"enRetard\": 1,",
                "    \"total\": 2",
                "}"
            ),
            resume.versJson()
        );
    }

    @Test
    void refuserParametresNuls() {

        assertThrows(
            NullPointerException.class,
            () -> ResumeTaches.calculer(null, AUJOURDHUI)
        );

        assertThrows(
            NullPointerException.class,
            () -> ResumeTaches.calculer(List.of(), null)
        );
    }
}
