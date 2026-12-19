package taskflow.service;
 
final class ValidateurTaches {
 
    private static final int LONGUEUR_MAXIMALE_TITRE = 150;
 
    private ValidateurTaches() {
    }
 
    static String validerTitre(String titre) {
 
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException(
                "Le titre de la tâche est obligatoire."
            );
        }
 
        String titreNettoye = titre.strip();
 
        if (titreNettoye.length() > LONGUEUR_MAXIMALE_TITRE) {
            throw new IllegalArgumentException(
                "Le titre ne doit pas dépasser 150 caractères."
            );
        }
 
        return titreNettoye;
    }
 
    static void validerIdentifiant(int id) {
 
        if (id <= 0) {
            throw new IllegalArgumentException(
                "L'identifiant doit être un entier positif."
            );
        }
    }
}