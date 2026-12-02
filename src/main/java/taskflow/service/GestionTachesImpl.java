package taskflow.service;
 
import taskflow.modele.Tache;
import taskflow.modele.Priorite;
import taskflow.modele.Statut;
 
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
 
public final class GestionTachesImpl implements GestionTaches {
 
    private final Map<Integer, Tache> taches = new LinkedHashMap<>();
 
    private int prochainId = 1;
 
    @Override
    public Tache ajouterTache(
            String titre,
            Priorite priorite,
            LocalDate echeance) {
 
        String titreNettoye = ValidateurTaches.validerTitre(titre);
 
        if (priorite == null) {
            priorite = Priorite.NORMALE;
        }
 
        if (prochainId <= 0 || prochainId == Integer.MAX_VALUE) {
            throw new IllegalStateException(
                "Aucun nouvel identifiant disponible."
            );
        }
 
        Tache tache = new Tache(
            prochainId,
            titreNettoye,
            priorite,
            echeance,
            Statut.A_FAIRE
        );
 
        taches.put(prochainId, tache);
 
        prochainId++;
 
        return tache;
    }
 
    @Override
    public List<Tache> obtenirToutesLesTaches() {
 
        return Collections.unmodifiableList(
            new ArrayList<>(taches.values())
        );
    }
 
    @Override
    public Tache trouverParId(int id) {
 
        Tache tache = taches.get(id);
 
        if (tache == null) {
            throw new IllegalArgumentException(
                "Identifiant inconnu : " + id
            );
        }
 
        return tache;
    }
 
    @Override
    public boolean terminerTache(int id) {
 
        ValidateurTaches.validerIdentifiant(id);
 
        Tache tache = trouverParId(id);
 
        if (tache.getStatut() == Statut.TERMINEE) {
            return false;
        }
 
        tache.terminer();
 
        return true;
    }
 
    @Override
    public void modifierPriorite(int id, Priorite priorite) {
 
        ValidateurTaches.validerIdentifiant(id);
 
        if (priorite == null) {
            throw new IllegalArgumentException(
                "La priorité est obligatoire."
            );
        }
 
        Tache tache = trouverParId(id);
 
        if (tache.getPriorite() == priorite) {
            return;
        }
 
        tache.setPriorite(priorite);
    }
 
    @Override
    public void modifierEcheance(int id, LocalDate nouvelleDate) {
 
        ValidateurTaches.validerIdentifiant(id);
 
        if (nouvelleDate == null) {
            throw new IllegalArgumentException(
                "La nouvelle échéance est obligatoire."
            );
        }
 
        Tache tache = trouverParId(id);
 
        tache.modifierEcheance(nouvelleDate);
    }
 
    @Override
    public void ajouterEcheance(int id, LocalDate date) {
 
        ValidateurTaches.validerIdentifiant(id);
 
        if (date == null) {
            throw new IllegalArgumentException(
                "La date d'échéance est obligatoire."
            );
        }
 
        Tache tache = trouverParId(id);
 
        tache.ajouterEcheance(date);
    }
 
    @Override
    public boolean supprimerEcheance(int id) {
 
        ValidateurTaches.validerIdentifiant(id);
 
        Tache tache = trouverParId(id);
 
        return tache.supprimerEcheance();
    }
 
    @Override
    public void remplacerToutes(List<Tache> nouvellesTaches) {
 
        if (nouvellesTaches == null) {
            throw new IllegalArgumentException(
                "La liste des tâches ne peut pas être nulle."
            );
        }
 
        Map<Integer, Tache> nouvelles =
            new LinkedHashMap<>();
 
        int maxId = 0;
 
        for (Tache tache : nouvellesTaches) {
 
            if (tache == null) {
                throw new IllegalArgumentException(
                    "Une tâche chargée ne peut pas être nulle."
                );
            }
 
            int id = tache.getId();
 
            if (id <= 0) {
                throw new IllegalArgumentException(
                    "Identifiant invalide : " + id
                );
            }
 
            if (nouvelles.containsKey(id)) {
                throw new IllegalArgumentException(
                    "Identifiant dupliqué : " + id
                );
            }
 
            nouvelles.put(id, tache);
 
            maxId = Math.max(maxId, id);
        }
 
        if (maxId == Integer.MAX_VALUE) {
            throw new IllegalArgumentException(
                "Impossible de générer un nouvel identifiant."
            );
        }
 
        taches.clear();
 
        taches.putAll(nouvelles);
 
        prochainId = maxId + 1;
    }
}