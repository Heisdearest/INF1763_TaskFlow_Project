package taskflow.configuration;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests de configuration de TaskFlow")
class ConfigurationTest {

    private static final String CLE_TEST = "cle-fictive-test";

    private Map<String, String> variablesValides() {
        return new HashMap<>(
            Map.of("RAPPORTS_CLE", CLE_TEST)
        );
    }

    @Test
    void utiliserEnvironnementParDefaut() {

        Configuration configuration = new Configuration(
            variablesValides(),
            new Properties()
        );

        assertEquals("dev", configuration.getEnvironnement());
    }

    @ParameterizedTest
    @ValueSource(strings = {"dev", "test", "prod"})
    void accepterEnvironnementsValides(String environnement) {

        Map<String, String> variables = variablesValides();

        variables.put("APP_ENV", environnement);

        Configuration configuration = new Configuration(
            variables,
            new Properties()
        );

        assertEquals(
            environnement,
            configuration.getEnvironnement()
        );

        assertEquals(
            "https://" + environnement
                + ".rapports.example.invalid",
            configuration.getUrlRapports()
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"local", "production", "DEV", "", "   "})
    void refuserEnvironnementsInvalides(String environnement) {

        Map<String, String> variables = variablesValides();

        variables.put("APP_ENV", environnement);

        assertThrows(
            IllegalArgumentException.class,
            () -> new Configuration(
                variables,
                new Properties()
            )
        );
    }

    @Test
    void nettoyerEnvironnement() {

        Map<String, String> variables = variablesValides();

        variables.put("APP_ENV", "  test  ");

        Configuration configuration = new Configuration(
            variables,
            new Properties()
        );

        assertEquals("test", configuration.getEnvironnement());
    }

    @Test
    void utiliserCheminDonneesParDefaut() {

        Configuration configuration = new Configuration(
            variablesValides(),
            new Properties()
        );

        assertEquals(
            Path.of("data", "taches.tf1"),
            configuration.getCheminDonnees()
        );
    }

    @Test
    void utiliserDossierExportsParDefaut() {

        Configuration configuration = new Configuration(
            variablesValides(),
            new Properties()
        );

        assertEquals(
            Path.of("exports"),
            configuration.getDossierExports()
        );
    }

    @Test
    void utiliserCleRapports() {

        Configuration configuration = new Configuration(
            variablesValides(),
            new Properties()
        );

        assertEquals(
            CLE_TEST,
            configuration.getCleRapports()
        );
    }

    @Test
    void utiliserVariablesEnvironnement() {

        Map<String, String> variables = variablesValides();

        variables.put(
            "TASKFLOW_DONNEES",
            "mes donnees/taches.tf1"
        );

        variables.put(
            "TASKFLOW_EXPORTS",
            "mes exports"
        );

        variables.put(
            "RAPPORTS_URL",
            "https://rapports.test.invalid"
        );

        Configuration configuration = new Configuration(
            variables,
            new Properties()
        );

        assertAll(
            () -> assertEquals(
                Path.of("mes donnees", "taches.tf1"),
                configuration.getCheminDonnees()
            ),

            () -> assertEquals(
                Path.of("mes exports"),
                configuration.getDossierExports()
            ),

            () -> assertEquals(
                "https://rapports.test.invalid",
                configuration.getUrlRapports()
            )
        );
    }

    @Test
    void donnerPrioriteAuxProprietesJvm() {

        Map<String, String> variables = variablesValides();

        variables.put("TASKFLOW_DONNEES", "env/taches.tf1");
        variables.put("TASKFLOW_EXPORTS", "env-exports");
        variables.put("RAPPORTS_URL", "https://env.invalid");

        Properties proprietes = new Properties();

        proprietes.setProperty(
            "taskflow.donnees",
            "jvm/taches.tf1"
        );

        proprietes.setProperty(
            "taskflow.exports",
            "jvm-exports"
        );

        proprietes.setProperty(
            "rapports.url",
            "https://jvm.invalid"
        );

        proprietes.setProperty(
            "rapports.cle",
            "cle-fictive-jvm"
        );

        Configuration configuration = new Configuration(
            variables,
            proprietes
        );

        assertAll(
            () -> assertEquals(
                Path.of("jvm", "taches.tf1"),
                configuration.getCheminDonnees()
            ),

            () -> assertEquals(
                Path.of("jvm-exports"),
                configuration.getDossierExports()
            ),

            () -> assertEquals(
                "https://jvm.invalid",
                configuration.getUrlRapports()
            ),

            () -> assertEquals(
                "cle-fictive-jvm",
                configuration.getCleRapports()
            )
        );
    }

    @Test
    void refuserCleRapportsAbsente() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Configuration(
                Map.of(),
                new Properties()
            )
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   "})
    void refuserCleRapportsVide(String cle) {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Configuration(
                Map.of("RAPPORTS_CLE", cle),
                new Properties()
            )
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "TASKFLOW_DONNEES",
        "TASKFLOW_EXPORTS",
        "RAPPORTS_URL"
    })
    void refuserVariableVide(String nomVariable) {

        Map<String, String> variables = variablesValides();

        variables.put(nomVariable, "   ");

        assertThrows(
            IllegalArgumentException.class,
            () -> new Configuration(
                variables,
                new Properties()
            )
        );
    }

    @Test
    void refuserProprieteJvmVideMalgreVariableValide() {

        Properties proprietes = new Properties();

        proprietes.setProperty("rapports.cle", " ");

        assertThrows(
            IllegalArgumentException.class,
            () -> new Configuration(
                variablesValides(),
                proprietes
            )
        );
    }

    @Test
    void refuserVariablesNulles() {

        assertThrows(
            NullPointerException.class,
            () -> new Configuration(
                null,
                new Properties()
            )
        );
    }

    @Test
    void refuserProprietesJvmNulles() {

        assertThrows(
            NullPointerException.class,
            () -> new Configuration(
                variablesValides(),
                null
            )
        );
    }

    @Test
    void nePasModifierParametresRecus() {

        Map<String, String> variables = variablesValides();

        Properties proprietes = new Properties();

        proprietes.setProperty("taskflow.exports", "exports-test");

        Map<String, String> copieVariables =
            new HashMap<>(variables);

        Properties copieProprietes = new Properties();

        copieProprietes.putAll(proprietes);

        new Configuration(variables, proprietes);

        assertEquals(copieVariables, variables);

        assertEquals(copieProprietes, proprietes);
    }

    @Test
    void nettoyerCheminsEtUrl() {

        Map<String, String> variables = variablesValides();

        variables.put("TASKFLOW_DONNEES", "  data/test.tf1  ");
        variables.put("TASKFLOW_EXPORTS", "  exports-test  ");
        variables.put("RAPPORTS_URL", "  https://test.invalid  ");

        Configuration configuration = new Configuration(
            variables,
            new Properties()
        );

        assertAll(
            () -> assertEquals(
                Path.of("data", "test.tf1"),
                configuration.getCheminDonnees()
            ),

            () -> assertEquals(
                Path.of("exports-test"),
                configuration.getDossierExports()
            ),

            () -> assertEquals(
                "https://test.invalid",
                configuration.getUrlRapports()
            )
        );
    }
}