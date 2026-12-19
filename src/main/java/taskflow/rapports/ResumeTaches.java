package taskflow.rapports;

import taskflow.modele.Statut;
import taskflow.modele.Tache;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Statistiques d'avancement d'une liste de tâches.
 *
 * Le calcul lit les tâches sans jamais les modifier.
 */
public final class ResumeTaches {

    private final int nombreAFaire;
    private final int nombreTerminees;
    private final int nombreEnRetard;

    private ResumeTaches(
        int nombreAFaire,
        int nombreTerminees,
        int nombreEnRetard
    ) {
        this.nombreAFaire = nombreAFaire;
        this.nombreTerminees = nombreTerminees;
        this.nombreEnRetard = nombreEnRetard;
    }

    /**
     * Calcule le résumé des tâches à la date indiquée.
     *
     * Une tâche est en retard lorsqu'elle est encore à faire
     * et que son échéance est antérieure à la date du jour.
     * Une tâche dont l'échéance est aujourd'hui n'est pas en retard.
     */
    public static ResumeTaches calculer(
        List<Tache> taches,
        LocalDate aujourdhui
    ) {
        Objects.requireNonNull(taches, "taches");
        Objects.requireNonNull(aujourdhui, "aujourdhui");

        int aFaire = 0;
        int terminees = 0;
        int enRetard = 0;

        for (Tache tache : taches) {

            if (tache.getStatut() == Statut.TERMINEE) {
                terminees++;
                continue;
            }

            aFaire++;

            LocalDate echeance = tache.getEcheance();

            if (echeance != null && echeance.isBefore(aujourdhui)) {
                enRetard++;
            }
        }

        return new ResumeTaches(aFaire, terminees, enRetard);
    }

    public int getNombreAFaire() {
        return nombreAFaire;
    }

    public int getNombreTerminees() {
        return nombreTerminees;
    }

    public int getNombreEnRetard() {
        return nombreEnRetard;
    }

    public int getNombreTotal() {
        return nombreAFaire + nombreTerminees;
    }

    public boolean estVide() {
        return getNombreTotal() == 0;
    }

    /**
     * Contenu JSON qui serait transmis au service de rapports.
     */
    public List<String> versJson() {
        return List.of(
            "{",
            "    \"aFaire\": " + nombreAFaire + ",",
            "    \"terminees\": " + nombreTerminees + ",",
            "    \"enRetard\": " + nombreEnRetard + ",",
            "    \"total\": " + getNombreTotal(),
            "}"
        );
    }
}
