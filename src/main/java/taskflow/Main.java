package taskflow;
 
import taskflow.console.MenuConsole;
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
 
        Path cheminFichierSauvegarde =
            Path.of("data", "taches.tf1");
 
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
                cheminFichierSauvegarde
            ).executer();
 
        } finally {
 
            LOGGER.info("Arrêt de TaskFlow.");
        }
    }
}