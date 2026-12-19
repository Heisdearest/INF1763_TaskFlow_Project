package taskflow.rapports;

import taskflow.configuration.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Envoi simulé du résumé des tâches au service de rapports.
 *
 * Aucun appel réseau n'est effectué : le service indique
 * seulement ce qui serait envoyé, et à quelle adresse.
 * La clé n'est jamais affichée en clair.
 */
public final class ServiceRapports {

    private static final int CARACTERES_VISIBLES = 4;
    private static final String MASQUE = "****";

    private final String environnement;
    private final String url;
    private final String cle;

    public ServiceRapports(
        String environnement,
        String url,
        String cle
    ) {
        this.environnement = exiger(environnement, "environnement");
        this.url = exiger(url, "url");
        this.cle = exiger(cle, "cle");
    }

    /**
     * Crée le service à partir de la configuration de TaskFlow.
     */
    public static ServiceRapports depuis(Configuration configuration) {
        Objects.requireNonNull(configuration, "configuration");

        return new ServiceRapports(
            configuration.getEnvironnement(),
            configuration.getUrlRapports(),
            configuration.getCleRapports()
        );
    }

    /**
     * Masque un secret : seuls les quatre premiers caractères
     * restent visibles, suivis de « **** ».
     */
    public static String masquer(String secret) {
        if (secret == null) {
            return MASQUE;
        }

        return secret.substring(
            0,
            Math.min(CARACTERES_VISIBLES, secret.length())
        ) + MASQUE;
    }

    /**
     * Simule l'envoi du résumé et retourne les lignes à afficher.
     */
    public List<String> simulerEnvoi(ResumeTaches resume) {
        Objects.requireNonNull(resume, "resume");

        List<String> lignes = new ArrayList<>();

        lignes.add("Environnement : " + environnement);
        lignes.add("Envoi (simulé) vers : " + url);
        lignes.add("Clé d'API : " + masquer(cle));
        lignes.addAll(resume.versJson());
        lignes.add("Résumé envoyé (simulation, aucun appel réseau).");

        return lignes;
    }

    public String getEnvironnement() {
        return environnement;
    }

    public String getUrl() {
        return url;
    }

    private static String exiger(String valeur, String nom) {
        Objects.requireNonNull(valeur, nom);

        if (valeur.isBlank()) {
            throw new IllegalArgumentException(
                "Paramètre du service de rapports vide : " + nom + "."
            );
        }

        return valeur.strip();
    }
}
