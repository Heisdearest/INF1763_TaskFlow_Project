package taskflow.rapports;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import taskflow.configuration.Configuration;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests du service de rapports (TF-18)")
class ServiceRapportsTest {

    private static final String CLE = "cle-fictive-test";
    private static final String URL =
        "https://test.rapports.example.invalid";

    private final ServiceRapports service =
        new ServiceRapports("test", URL, CLE);

    private final ResumeTaches resumeVide =
        ResumeTaches.calculer(List.of(), LocalDate.of(2026, 12, 18));

    @ParameterizedTest
    @CsvSource({
        "cle-fictive-test, cle-****",
        "abcd,             abcd****",
        "abc,              abc****",
        "a,                a****"
    })
    void masquerCle(String secret, String attendu) {

        assertEquals(attendu, ServiceRapports.masquer(secret));
    }

    @Test
    void masquerCleVideOuNulle() {

        assertEquals("****", ServiceRapports.masquer(""));
        assertEquals("****", ServiceRapports.masquer(null));
    }

    @Test
    void neJamaisAfficherLaCleEnClair() {

        List<String> lignes = service.simulerEnvoi(resumeVide);

        assertTrue(lignes.contains("Clé d'API : cle-****"));

        for (String ligne : lignes) {
            assertFalse(
                ligne.contains(CLE),
                "La clé apparaît en clair : " + ligne
            );
        }
    }

    @Test
    void afficherAdresseEtEnvironnement() {

        List<String> lignes = service.simulerEnvoi(resumeVide);

        assertEquals("Environnement : test", lignes.get(0));
        assertEquals("Envoi (simulé) vers : " + URL, lignes.get(1));
        assertEquals(
            "Résumé envoyé (simulation, aucun appel réseau).",
            lignes.get(lignes.size() - 1)
        );
    }

    @Test
    void inclureLeContenuJson() {

        List<String> lignes = service.simulerEnvoi(resumeVide);

        assertTrue(lignes.containsAll(resumeVide.versJson()));
    }

    @Test
    void creerDepuisConfiguration() {

        Configuration configuration = new Configuration(
            Map.of("APP_ENV", "prod", "RAPPORTS_CLE", "cle-fictive-prod"),
            new Properties()
        );

        ServiceRapports depuisConfiguration =
            ServiceRapports.depuis(configuration);

        assertEquals("prod", depuisConfiguration.getEnvironnement());
        assertEquals(
            "https://prod.rapports.example.invalid",
            depuisConfiguration.getUrl()
        );
        assertTrue(
            depuisConfiguration.simulerEnvoi(resumeVide)
                .contains("Clé d'API : cle-****")
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void refuserParametresVides(String vide) {

        assertThrows(
            IllegalArgumentException.class,
            () -> new ServiceRapports("test", vide, CLE)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new ServiceRapports("test", URL, vide)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new ServiceRapports(vide, URL, CLE)
        );
    }

    @Test
    void refuserParametresNuls() {

        assertThrows(
            NullPointerException.class,
            () -> new ServiceRapports("test", null, CLE)
        );

        assertThrows(
            NullPointerException.class,
            () -> new ServiceRapports("test", URL, null)
        );

        assertThrows(
            NullPointerException.class,
            () -> service.simulerEnvoi(null)
        );
    }
}
