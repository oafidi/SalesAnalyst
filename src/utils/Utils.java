package utils;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import model.Vente;


public class Utils {

    // Empêche l’instanciation de la classe utilitaire
    private Utils() {}

    // Affiche une alerte avec un message et une icône personnalisée
    public static void showAlert(AlertType type, String message, String iconPath) {
        Alert alert = new Alert(type);
        alert.setTitle(type == AlertType.ERROR ? "Erreur" : "Information");
        alert.setHeaderText(null);
        alert.setContentText(message);

        if (iconPath != null && !iconPath.isEmpty()) {
            try {
                Image iconImage = new Image(Utils.class.getResourceAsStream(iconPath));
                if (!iconImage.isError()) {
                    Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
                    stage.getIcons().add(iconImage);
                    ImageView icon = new ImageView(iconImage);
                    icon.setFitHeight(48);
                    icon.setFitWidth(48);
                    alert.setGraphic(icon);
                } else {
                    System.err.println("Erreur de chargement d’image : " + iconPath);
                }
            } catch (Exception e) {
                System.err.println("Échec de chargement de l'icône depuis : " + iconPath);
                e.printStackTrace();
            }
        }

        alert.showAndWait();
    }

    // Met en majuscule la première lettre
    public static String capitalizeFirstLetter(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    // Valide les champs saisis dans un formulaire de vente
    public static boolean isValidInput(String produit, String categorie, String quantiteStr, String prixStr, LocalDate dateVente) {
        if (produit.isEmpty() || categorie == null || quantiteStr.isEmpty() || prixStr.isEmpty() || dateVente == null) {
            Utils.showAlert(Alert.AlertType.ERROR, "Veuillez remplir tous les champs.", "/resources/error.png");
            return false;
        }

        int quantite;
        double prixUnitaire;

        try {
            quantite = Integer.parseInt(quantiteStr);
            prixUnitaire = Double.parseDouble(prixStr);
        } catch (NumberFormatException e) {
            Utils.showAlert(Alert.AlertType.ERROR, "La quantité et le prix unitaire doivent être numériques.", "/resources/error.png");
            return false;
        }

        if (quantite < 0 || prixUnitaire < 0) {
            Utils.showAlert(Alert.AlertType.ERROR, "La quantité et le prix unitaire doivent être positifs.", "/resources/error.png");
            return false;
        }

        if (!isValidDate(dateVente.toString())) {
            Utils.showAlert(Alert.AlertType.ERROR, "La date de vente doit être dans les 3 dernières années.", "/resources/error.png");
            return false;
        }

        return true;
    }

    // Vérifie si la catégorie est valide
    public static boolean isValidCategory(String category) {
        HashSet<String> validCategories = new HashSet<>(Arrays.asList(
            "Electronique", "Vêtements", "Alimentation", "Maison", 
            "Beauté", "Sport", "Informatique", "Bureau"
        ));
        return category != null && !category.trim().isEmpty() && validCategories.contains(category);
    }

    // Vérifie si la date est bien au format et dans l’intervalle
    public static boolean isValidDate(String date) {
        String regex = "^\\d{4}-\\d{2}-\\d{2}$";
        if (date != null && date.matches(regex)) {
            try {
                LocalDate saleDate = LocalDate.parse(date);
                LocalDate today = LocalDate.now();
                LocalDate threeYearsAgo = today.minusYears(3);
                return !(saleDate.isAfter(today) || saleDate.isBefore(threeYearsAgo));
            } catch (DateTimeParseException e) {
                return false;
            }
        }
        return false;
    }

    // Vérifie si les en-têtes du CSV sont valides
    public static boolean validateHeaders(String[] headers) {
        String[] expected = {"id", "saledate", "product", "category", "quantity", "unitprice", "total"};
        for (int i = 0; i < expected.length; i++) {
            if (!headers[i].toLowerCase().contains(expected[i])) {
                return false;
            }
        }
        return true;
    }


    public static String showExportOptions() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Export Report");
        alert.setHeaderText(null);

        String iconPath = "/resources/success.png";

        if (iconPath != null && !iconPath.isEmpty()) {
            try {
                Image iconImage = new Image(Utils.class.getResourceAsStream(iconPath));
                if (!iconImage.isError()) {
                    Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
                    stage.getIcons().add(iconImage);
                    ImageView icon = new ImageView(iconImage);
                    icon.setFitHeight(48);
                    icon.setFitWidth(48);
                    alert.setGraphic(icon);
                } else {
                    System.err.println("Erreur de chargement d’image : " + iconPath);
                }
            } catch (Exception e) {
                System.err.println("Échec de chargement de l'icône depuis : " + iconPath);
                e.printStackTrace();
            }
        }
        Label message = new Label("Choose how you want to export your report:");
        message.setWrapText(true);
        alert.getDialogPane().setContent(message);
        ButtonType pdfButton = new ButtonType("PDF");
        ButtonType csvButton = new ButtonType("CSV");
        ButtonType bothButton = new ButtonType("Both");
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(pdfButton, csvButton, bothButton, cancelButton);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent()) {
            if (result.get() == pdfButton) return "PDF";
            if (result.get() == csvButton) return "CSV";
            if (result.get() == bothButton) return "BOTH";
        }

        return "CANCEL";
    }
    
    public static boolean isValidVente(Vente v) {
        // Vérification que l'ID est positif
        if (v.getId() <= 0) {
            return false;
        }
        
        // Vérification que la quantité est positive
        if (v.getQuantity() <= 0) {
            return false;
        }
        
        // Vérification que le prix unitaire est positif
        if (v.getUnitPrice() <= 0) {
            return false;
        }
        
        // Vérification que le total est positif
        if (v.getTotal() <= 0) {
            return false;
        }
        
        // Vérification que le total correspond au calcul (quantité * prix unitaire)
        // avec une petite marge d'erreur pour les arrondis de nombres à virgule flottante
        if (Math.abs(v.getTotal() - (v.getUnitPrice() * v.getQuantity())) >= 0.01) {
            return false;
        }
        
        // Vérification que la date est valide
        if (!Utils.isValidDate(v.getSaleDate())) {
            return false;
        }
        
        // Vérification que la catégorie est valide
        if (!Utils.isValidCategory(v.getCategory())) {
            return false;
        }
        
        // Vérification que le produit n'est pas vide
        if (v.getProduct() == null || v.getProduct().trim().isEmpty()) {
            return false;
        }
        
        // Si toutes les vérifications sont passées, la vente est valide
        return true;
    }
}
