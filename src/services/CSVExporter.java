package services;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.TableView;
import model.Vente;
import utils.Utils;

public class CSVExporter {
    public static void exportObservableListToCsv(TableView<Vente> LoadDB) {
        ObservableList<Vente> ventes = LoadDB.getItems();

        if (ventes.isEmpty()) {
            Utils.showAlert(Alert.AlertType.ERROR, "No Sales To Save", "/resources/error.png");
            return;
        }

        File folder = new File("VENTES_EXPORTED");
        if (!folder.exists()) folder.mkdir();

        int index = 1;
        File file;
        do {
            file = new File(folder, "Ventes_" + index + ".csv");
            index++;
        } while (file.exists());

        try (FileWriter fw = new FileWriter(file)) {
            fw.write("ID,SaleDate,Product,Category,Quantity,Unit Price,Total\n");
            for (Vente v : ventes) {
                fw.write(String.format("%d,%s,%s,%s,%d,%.2f,%.2f\n",
                        v.getId(),
                        v.getSaleDate(),
                        v.getProduct(),
                        v.getCategory(),
                        v.getQuantity(),
                        v.getUnitPrice(),
                        v.getTotal()));
            }
            Utils.showAlert(Alert.AlertType.INFORMATION,
                    "Sales exported successfully",
                    "/resources/success.png");
        } catch (IOException e) {
            Utils.showAlert(Alert.AlertType.ERROR,
                    "An error occurred while exporting:\n" + e.getMessage(),
                    "/resources/error.png");
        }
    }
}
