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
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;

public class ExcelExporter {

    private static final String[] ENTETES = {
        "Identifiant", "Titre", "Priorité",
        "Échéance", "Statut"
    };

    private static final String EXTENSION_EXCEL = ".xlsx";

    public File exporter(
            List<Tache> taches,
            File destination
    ) throws IOException {

        if (taches == null) {
            throw new IllegalArgumentException(
                "La liste des tâches est obligatoire."
            );
        }

        if (destination == null
                || destination.getPath().isBlank()) {

            throw new IllegalArgumentException(
                "Le fichier de destination est obligatoire."
            );
        }

        if (!destination.getName()
                .toLowerCase(Locale.ROOT)
                .endsWith(EXTENSION_EXCEL)) {

            destination = new File(
                destination.getPath() + EXTENSION_EXCEL
            );
        }

        Path chemin = destination.toPath()
                .toAbsolutePath()
                .normalize();

        Path dossier = chemin.getParent();

        if (dossier == null || !Files.exists(dossier)) {
            throw new IOException(
                "Le dossier de destination n'existe pas."
            );
        }

        if (!Files.isDirectory(dossier)) {
            throw new IOException(
                "Le chemin de destination n'est pas un dossier valide."
            );
        }

        if (Files.isDirectory(chemin)) {
            throw new IOException(
                "La destination correspond à un dossier."
            );
        }

        if (!Files.isWritable(dossier)) {
            throw new IOException(
                "Vous ne disposez pas des permissions "
                + "d'écriture dans ce dossier."
            );
        }

        if (Files.exists(chemin)
                && !Files.isWritable(chemin)) {

            throw new IOException(
                "Le fichier de destination n'est pas accessible "
                + "en écriture."
            );
        }

        Path fichierTemporaire = Files.createTempFile(
            dossier,
            "taskflow-export-",
            ".tmp"
        );

        try {

            try (
                Workbook classeur = new XSSFWorkbook();
                OutputStream sortie =
                    Files.newOutputStream(fichierTemporaire)
            ) {

                Sheet feuille = classeur.createSheet("Tâches");

                CellStyle styleEntete =
                    classeur.createCellStyle();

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

                    Row ligne =
                        feuille.createRow(numeroLigne++);

                    ligne.createCell(0).setCellValue(
                        String.valueOf(t.getId())
                    );

                    ligne.createCell(1).setCellValue(
                        t.getTitre()
                    );

                    ligne.createCell(2).setCellValue(
                        String.valueOf(t.getPriorite())
                    );

                    if (t.getEcheance() != null) {

                        ligne.createCell(3).setCellValue(
                            t.getEcheance().toString()
                        );
                    }

                    ligne.createCell(4).setCellValue(
                        String.valueOf(t.getStatut())
                    );
                }

                for (int i = 0; i < ENTETES.length; i++) {
                    feuille.autoSizeColumn(i);
                }

                classeur.write(sortie);
            }

            try {

                Files.move(
                    fichierTemporaire,
                    chemin,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
                );

            } catch (AtomicMoveNotSupportedException e) {

                Files.move(
                    fichierTemporaire,
                    chemin,
                    StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException | RuntimeException e) {

            try {
                Files.deleteIfExists(fichierTemporaire);
            } catch (IOException | RuntimeException nettoyage) {
                e.addSuppressed(nettoyage);
            }

            throw e;
        }

        return chemin.toFile();
    }
}