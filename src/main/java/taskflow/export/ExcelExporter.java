package taskflow.export;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import taskflow.modele.Tache; 

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class ExcelExporter {

    private static final String[] ENTETES =
            {"Identifiant", "Titre", "Priorité", "Échéance", "Statut"};

    public File exporter(List<Tache> taches, File destination) throws IOException {
        if (!destination.getName().toLowerCase().endsWith(".xlsx")) {
            destination = new File(destination.getPath() + ".xlsx");
        }

        try (Workbook classeur = new XSSFWorkbook();
             FileOutputStream sortie = new FileOutputStream(destination)) {

            Sheet feuille = classeur.createSheet("Tâches");

            CellStyle styleEntete = classeur.createCellStyle();
            Font gras = classeur.createFont();
            gras.setBold(true);
            styleEntete.setFont(gras);

            Row ligneEntete = feuille.createRow(0);
            for (int i = 0; i < ENTETES.length; i++) {
                Cell cellule = ligneEntete.createCell(i);
                cellule.setCellValue(ENTETES[i]);
                cellule.setCellStyle(styleEntete);
            }

            int numeroLigne = 1;
            for (Tache t : taches) {
                Row ligne = feuille.createRow(numeroLigne++);
                ligne.createCell(0).setCellValue(String.valueOf(t.getId()));      // VERIFIER
                ligne.createCell(1).setCellValue(t.getTitre());                   // VERIFIER
                ligne.createCell(2).setCellValue(String.valueOf(t.getPriorite())); // VERIFIER

                // Échéance absente : on ne crée aucune valeur, la cellule reste vide
                if (t.getEcheance() != null) {                                    // VERIFIER
                    ligne.createCell(3).setCellValue(t.getEcheance().toString());
                }

                ligne.createCell(4).setCellValue(String.valueOf(t.getStatut()));  // VERIFIER
            }

            for (int i = 0; i < ENTETES.length; i++) {
                feuille.autoSizeColumn(i);
            }
            classeur.write(sortie);
        }
        return destination;
    }
}