package taskflow.configuration;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;

public final class Configuration {

    private static final Set<String> ENVIRONNEMENTS =
        Set.of("dev", "test", "prod");

    private final String environnement;
    private final Path cheminDonnees;
    private final Path dossierExports;
    private final String urlRapports;
    private final String cleRapports;

    /**
     * Charge la configuration du processus courant.
     */
    public static Configuration charger() {
        return new Configuration(
            System.getenv(),
            System.getProperties()
        );
    }

    /**
     * Permet de fournir les variables et les propriétés JVM
     * explicitement, notamment pour les tests.
     *
     * Les arguments ne sont jamais modifiés.
     */
    public Configuration(
        Map<String, String> variables,
        Properties proprietesJvm
    ) {
        Objects.requireNonNull(variables, "variables");
        Objects.requireNonNull(proprietesJvm, "proprietesJvm");

        String environnementDemande = variables.get("APP_ENV");

        this.environnement = environnementDemande == null
            ? "dev"
            : environnementDemande.strip();

        if (!ENVIRONNEMENTS.contains(this.environnement)) {
            throw new IllegalArgumentException(
                "APP_ENV doit valoir dev, test ou prod."
            );
        }

        Properties fichiers = new Properties();

        chargerRessource(
            fichiers,
            "application.properties"
        );

        chargerRessource(
            fichiers,
            "application-" + this.environnement + ".properties"
        );

        this.cleRapports = resoudre(
            "rapports.cle",
            "RAPPORTS_CLE",
            variables,
            proprietesJvm,
            fichiers
        );

        this.cheminDonnees = Path.of(
            resoudre(
                "taskflow.donnees",
                "TASKFLOW_DONNEES",
                variables,
                proprietesJvm,
                fichiers
            ).strip()
        );

        this.dossierExports = Path.of(
            resoudre(
                "taskflow.exports",
                "TASKFLOW_EXPORTS",
                variables,
                proprietesJvm,
                fichiers
            ).strip()
        );

        this.urlRapports = resoudre(
            "rapports.url",
            "RAPPORTS_URL",
            variables,
            proprietesJvm,
            fichiers
        ).strip();
    }

    private static void chargerRessource(
        Properties destination,
        String nom
    ) {
        InputStream flux =
            Configuration.class.getResourceAsStream("/" + nom);

        if (flux == null) {
            throw new IllegalStateException(
                "Fichier de configuration introuvable : " + nom
            );
        }

        try (InputStreamReader lecteur = new InputStreamReader(
            flux,
            StandardCharsets.UTF_8
        )) {
            destination.load(lecteur);
        } catch (IOException e) {
            throw new IllegalStateException(
                "Impossible de lire le fichier de configuration : "
                + nom,
                e
            );
        }
    }

    private static String resoudre(
        String cle,
        String variable,
        Map<String, String> variables,
        Properties proprietesJvm,
        Properties fichiers
    ) {
        // Priorité 1 : paramètre JVM -D
        String valeur = proprietesJvm.getProperty(cle);

        // Priorité 2 : variable d'environnement
        if (valeur == null) {
            valeur = variables.get(variable);
        }

        // Priorités 3 et 4 : environnement, puis base.
        // Le fichier d'environnement a été chargé après la base.
        if (valeur == null) {
            valeur = fichiers.getProperty(cle);
        }

        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(
                "Configuration absente ou vide : définissez "
                + variable + " ou -D" + cle + "."
            );
        }

        return valeur;
    }

    public String getEnvironnement() {
        return environnement;
    }

    public Path getCheminDonnees() {
        return cheminDonnees;
    }

    public Path getDossierExports() {
        return dossierExports;
    }

    public String getUrlRapports() {
        return urlRapports;
    }

    public String getCleRapports() {
        return cleRapports;
    }
}