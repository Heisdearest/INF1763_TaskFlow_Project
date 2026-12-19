package taskflow;

import taskflow.configuration.Configuration;
import taskflow.console.MenuConsole;
import taskflow.rapports.ServiceRapports;
import taskflow.service.GestionTachesImpl;
import taskflow.stockage.ChargementTaches;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;

public class Main {

    private static final Logger LOGGER =
        LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        LOGGER.info("Démarrage de TaskFlow.");

        Configuration configuration;

        try {
            configuration = Configuration.charger();
        } catch (IllegalArgumentException | IllegalStateException e) {

            LOGGER.error(
                "Démarrage annulé : configuration invalide."
            );

            System.err.println(
                "ERREUR DE CONFIGURATION : " + e.getMessage()
            );

            System.exit(1);
            return;
        }

        LOGGER.info(
            "Configuration chargée pour l'environnement {}.",
            configuration.getEnvironnement()
        );

        Path cheminFichierSauvegarde =
            configuration.getCheminDonnees();

        GestionTachesImpl gestionnaireTaches =
            new GestionTachesImpl();

        try {

            gestionnaireTaches.remplacerToutes(
                ChargementTaches.charger(
                    cheminFichierSauvegarde
                )
            );

            LOGGER.info(
                "Chargement réussi : {} tâche(s).",
                gestionnaireTaches.obtenirToutesLesTaches().size()
            );

        } catch (IOException | IllegalArgumentException e) {

            LOGGER.error(
                "Impossible de charger les tâches. Type d'erreur : {}",
                e.getClass().getSimpleName()
            );

            System.err.println(
                "ERREUR : impossible de charger les tâches."
            );

            System.err.println(
                "Détail : " + e.getMessage()
            );

            System.err.println(
                "Le fichier de sauvegarde est peut-être "
                + "invalide ou corrompu."
            );

            System.err.println(
                "Aucune modification n'a été apportée "
                + "au fichier de sauvegarde."
            );

            System.err.println(
                "L'application ne démarrera pas afin "
                + "d'éviter d'écraser les données existantes."
            );

            LOGGER.info("Arrêt de TaskFlow après échec du chargement.");

            System.exit(1);
            return;
        }

        try {

            new MenuConsole(
                gestionnaireTaches,
                cheminFichierSauvegarde,
                configuration.getDossierExports(),
                ServiceRapports.depuis(configuration)
            ).executer();

        } finally {

            LOGGER.info("Arrêt de TaskFlow.");
        }
    }
}