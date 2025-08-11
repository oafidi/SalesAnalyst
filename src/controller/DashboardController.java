package controller;



import java.io.BufferedReader;

import java.io.File;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;

import dao.Crud;
import dao.DashboardCharts;
import dao.DashboardKPIS;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;

import javafx.scene.Parent;
import javafx.scene.Scene;

import javafx.scene.chart.BarChart;

import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.image.Image;

import com.itextpdf.text.DocumentException;

import javafx.scene.image.ImageView;

import javafx.util.converter.IntegerStringConverter;
import javafx.util.converter.DoubleStringConverter;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.MonthlySalesStat;
import model.ProductStat;
import model.SalesData;
import model.Vente;
import services.CSVExporter;
import services.HistoriqueService;
import services.PDFExporter;
import utils.Utils;



public class DashboardController implements Initializable {
    @FXML private Button AddSalesBtn;
    @FXML private Button AnalyzeAnomaliesBtn;
    @FXML private PieChart BestSellingProductsShare;
    @FXML private Button ExportReportsBtn;
    @FXML private Label HomeBestSelling;
    @FXML private Button HomeBtn;
    @FXML private LineChart<String, Number> HomeMonthlySalesTrend;
    @FXML private Label HomeNumberofProducts;
    @FXML private Label HomeTotalLeads;
    @FXML private Label HomeTotalSales;
    @FXML private BarChart<String, Number> HomeTotalSalesByCategory;
    @FXML private AnchorPane Home_form;
    @FXML private Button LoadCsvBtn;
    @FXML private TextField LoadCsvSearch;
    @FXML private TableView<Vente> LoadCsvTableView;
    @FXML private TableColumn<Vente, Integer> LoadCsv_ID;
    @FXML private TableColumn<Vente, String> LoadCsv_SaleDate;
    @FXML private TableColumn<Vente, String> LoadCsv_Product;
    @FXML private TableColumn<Vente, String> LoadCsv_Category;
    @FXML private TableColumn<Vente, Integer> LoadCsv_Quantity;
    @FXML private TableColumn<Vente, Double> LoadCsv_UnitPrice;
    @FXML private TableColumn<Vente, Double> LoadCsv_Total;
    @FXML private Label LoadDataAnomalyRate;
    @FXML private Button LoadDataBtn;
    @FXML private ScatterChart<String, Number> LoadDataScatterPlot;
    @FXML private AnchorPane LoadData_form;
    @FXML private AnchorPane Main_form;
    @FXML private Button SaveToDataBaseBtn;
    @FXML private Button logout;
    @FXML private DatePicker EndTime;
    @FXML private ComboBox<String> CategoryFiltre;
    @FXML private ComboBox<String> SalesCash;
    @FXML private Button Top5_Label;
    @FXML private DatePicker StartTime;
    @FXML private Button AddButton;
    @FXML private ComboBox<String> AddCategory;
    @FXML private TextField AddProdName;
    @FXML private TextField AddQuantity;
    @FXML private DatePicker AddSaleDate;
    @FXML private TextField AddUnitPrice;
    @FXML private VBox ADDFORM;
    @FXML private Hyperlink hyperlink;
    @FXML private VBox DELTEFORM;
    @FXML private Button DeleteButton;
    @FXML private TextField DeleteProdId;
    @FXML private TextField DeleteWhy;
    @FXML private AnchorPane AddSalesForm;
    @FXML private TableView<Vente> LoadDB;
    @FXML private TableColumn<Vente, String> Product;
    @FXML private TableColumn<Vente, Integer> Quantity;
    @FXML private TableColumn<Vente, String> SaleDate;
    @FXML private TableColumn<Vente, Double> Total;
    @FXML private TableColumn<Vente, Double> UnitPrice;
    @FXML private TableColumn<Vente, String> Category;
    @FXML private TableColumn<Vente, Integer> ID;
    @FXML private AnchorPane KpiContainer;
    @FXML private VBox FILTERFORM2;
    @FXML private Button FilterButton2;
    @FXML private ComboBox<String> FilterCategory2;
    @FXML private DatePicker FilterEndDate2;
    @FXML private DatePicker FilterStartDate2;
    private String Top5 = "DESC";
    private final ObservableList<Vente> data = FXCollections.observableArrayList();
    private ObservableList<Vente> VenteList = FXCollections.observableArrayList();
    
    public void updateHomeTotalLeads() throws ClassNotFoundException
    {
        String categoryFilter = CategoryFiltre.getValue() != null ? CategoryFiltre.getValue().toString() : "All Categories";
        LocalDate startDate = StartTime.getValue();
        LocalDate endDate = EndTime.getValue();

        DashboardKPIS dao = new DashboardKPIS();
        int totalLeads = dao.getTotalLeads(categoryFilter, startDate, endDate);

        HomeTotalLeads.setText(totalLeads + " leads");
    }

    public void updateHomeTotalSales() throws ClassNotFoundException {
    	String categoryFilter = CategoryFiltre.getValue() != null ? CategoryFiltre.getValue().toString() : "All Categories";
        LocalDate startDate = StartTime.getValue();
        LocalDate endDate = EndTime.getValue();

        DashboardKPIS dao = new DashboardKPIS();
        double totalSales = dao.getTotalSales(categoryFilter, startDate, endDate);

        HomeTotalSales.setText(String.format("%.2f $", totalSales / 10)); 
    }
    
    public void updateBestSellingProduct() throws ClassNotFoundException {
        String categoryFilter = CategoryFiltre.getValue() != null ? CategoryFiltre.getValue().toString() : "All Categories";
        String salesCashValue = SalesCash.getValue() != null ? SalesCash.getValue().toString() : "Sales";
        LocalDate startDate = StartTime.getValue();
        LocalDate endDate = EndTime.getValue();

        DashboardKPIS dao = new DashboardKPIS();
        DashboardKPIS.BestSellingResult result = dao.getBestSellingProduct(categoryFilter, salesCashValue, startDate, endDate);

        String metricText;
        if ("Sales".equals(salesCashValue))
            metricText = String.format("%.2f $", result.totalMetric / 10);
        else
            metricText = String.valueOf((int) result.totalMetric);
        HomeBestSelling.setText(result.product + " - " + metricText);
    }
    
    public void updateHomeNumberofProducts() throws ClassNotFoundException {
        String categoryFilter = CategoryFiltre.getValue() != null ? CategoryFiltre.getValue().toString() : "All Categories";

        DashboardKPIS dao = new DashboardKPIS();
        int totalProducts = dao.getNumberOfProducts(categoryFilter);

        HomeNumberofProducts.setText(totalProducts + " products");
    }

    public void updateBestSellingProductShare() throws ClassNotFoundException {
        String categoryFilter = (CategoryFiltre.getValue() != null) ? CategoryFiltre.getValue().toString() : "All Categories";
        String salesCashValue = (SalesCash.getValue() != null) ? SalesCash.getValue().toString() : "Sales";
        LocalDate startDate = StartTime.getValue();
        LocalDate endDate = EndTime.getValue();

        // swap ascendant / descendant
        if (Top5_Label != null && Top5_Label.getText().equals("Top 5 Best")) {
            Top5 = "ASC";
            Top5_Label.setText("Top 5 Bad");
        } else {
            Top5 = "DESC";
            Top5_Label.setText("Top 5 Best");
        }

        try {
            DashboardCharts dao = new DashboardCharts();
            List<ProductStat> bestSellingList = dao.getBestSellingProducts(categoryFilter, salesCashValue, startDate, endDate, Top5);
            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
            for (ProductStat stat : bestSellingList) {
                String label = salesCashValue.equals("Sales")
                        ? String.format("%.2f", stat.getValue())
                        : String.valueOf((int) stat.getValue());

                pieChartData.add(new PieChart.Data(stat.getProduct() + " (" + label + ")", stat.getValue()));
            }

            BestSellingProductsShare.setData(pieChartData);
            BestSellingProductsShare.setTitle("Top 5 Best Products");
            BestSellingProductsShare.setLabelsVisible(true);
            BestSellingProductsShare.setLegendVisible(true);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
 
    public void updateMonthlySalesTrend() throws ClassNotFoundException {
        String salesCashValue = (SalesCash.getValue() != null) ? SalesCash.getValue().toString() : "Sales";
        String categoryFilter = (CategoryFiltre.getValue() != null) ? CategoryFiltre.getValue().toString() : "All Categories";
        LocalDate startDate = StartTime.getValue();
        LocalDate endDate = EndTime.getValue();

        try {
        	DashboardCharts dao = new DashboardCharts();
            List<MonthlySalesStat> monthlyStats = dao.getMonthlySalesTrend(categoryFilter, salesCashValue, startDate, endDate);

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(salesCashValue.equals("Sales") ? "Ventes Mensuelles (Montant)" : "Ventes Mensuelles (Quantité)");

            for (MonthlySalesStat stat : monthlyStats) {
                String capitalizedMonth = Utils.capitalizeFirstLetter(stat.getMonthName());
                series.getData().add(new XYChart.Data<>(capitalizedMonth, stat.getMonthlySales()));
            }

            HomeMonthlySalesTrend.getData().clear();
            HomeMonthlySalesTrend.getData().add(series);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateTotalSalesByCategory() throws ClassNotFoundException {
        String categoryFilter = CategoryFiltre.getValue() != null ? CategoryFiltre.getValue().toString() : "All Categories";
        String salesCashValue = SalesCash.getValue() != null ? SalesCash.getValue().toString() : "Sales";
        LocalDate startDate = StartTime.getValue();
        LocalDate endDate = EndTime.getValue();

        try {
            List<SalesData> salesList = DashboardCharts.getTotalSalesByCategoryOrProduct(categoryFilter, salesCashValue, startDate, endDate);

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(salesCashValue.equals("Sales") ? "Total Sales" : "Total Leads");
            for (SalesData data : salesList) {
                series.getData().add(new XYChart.Data<>(data.getLabel(), data.getTotalSales()));
            }

            HomeTotalSalesByCategory.getData().clear();
            HomeTotalSalesByCategory.getData().add(series);

            HomeTotalSalesByCategory.getXAxis().setLabel(
                    categoryFilter.equals("All Categories") ? "Categories" : "Products"
            );
            HomeTotalSalesByCategory.getYAxis().setLabel(
                    salesCashValue.equals("Sales") ? "Total Sales" : "Total Leads"
            );

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    @FXML
    public void refresh() {
    	populateScatterChartFromValidVentes(ventesValides);
    }
    
    public void populateScatterChartFromValidVentes(List<Vente> validVentes) {
        LoadDataScatterPlot.getData().clear(); // Réinitialiser

        // Regrouper les ventes par catégorie
        Map<String, List<Vente>> ventesParCategorie = new HashMap<>();

        for (Vente vente : validVentes) {
            ventesParCategorie.computeIfAbsent(vente.getCategory(), k -> new ArrayList<>()).add(vente);
        }

        for (Map.Entry<String, List<Vente>> entry : ventesParCategorie.entrySet()) {
            String category = entry.getKey();
            List<Vente> ventes = entry.getValue();

            // Trier les ventes de cette catégorie par unitPrice croissant
            ventes.sort(Comparator.comparingDouble(Vente::getUnitPrice));

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(category);

            for (Vente vente : ventes) {
                String unitPriceStr = String.format("%.2f", vente.getUnitPrice()); // Convertir en String
                int quantity = vente.getQuantity();
                series.getData().add(new XYChart.Data<>(unitPriceStr, quantity));
            }

            LoadDataScatterPlot.getData().add(series);
        }
    }


    @FXML
    private void onFilterButton2Click() throws SQLException {
        // Récupérer les valeurs du formulaire
        String selectedCategory = FilterCategory2.getValue();
        LocalDate startDate = FilterStartDate2.getValue();
        LocalDate endDate = FilterEndDate2.getValue();

        // Créer une nouvelle liste filtrée
        ObservableList<Vente> filteredVentes = FXCollections.observableArrayList();

        // Formateur pour convertir la date string en LocalDate
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // Change ce format si nécessaire

        for (Vente v : VenteList) {
            // Convertir la date de vente en LocalDate
            LocalDate saleDate = null;
            try {
                saleDate = LocalDate.parse(v.getSaleDate(), formatter);
            } catch (Exception e) {
                // Si la conversion échoue (date invalide), passer à l'élément suivant
                continue;
            }

            // Comparer les critères de filtrage
            boolean matchesCategory = (selectedCategory == null || v.getCategory().equals(selectedCategory));
            boolean matchesStartDate = (startDate == null || !saleDate.isBefore(startDate));
            boolean matchesEndDate = (endDate == null || !saleDate.isAfter(endDate));

            // Si la vente correspond aux critères de filtrage
            if (matchesCategory && matchesStartDate && matchesEndDate) {
                filteredVentes.add(v);
            }
        }

        // Mettre à jour la liste observable avec les ventes filtrées
        //VenteList.setAll(filteredVentes); // Remplacer toute la liste par les données filtrées

        // Mettre à jour l'affichage
        LoadDB.setItems(filteredVentes);
    }



    public void logout() throws IOException {
        Utils.showAlert(Alert.AlertType.CONFIRMATION, 
                        "Are you sure you want to logout?", 
                        "/resources/really.png");
        Stage stage2 = (Stage) logout.getScene().getWindow();
        stage2.close();
        Parent root = FXMLLoader.load(getClass().getResource("/view/Login.fxml"));
        Stage stage = new Stage();
        Scene scene = new Scene(root);
        stage.setResizable(false);
        scene.getStylesheets().add(getClass().getResource("/view/DesignDashboard.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    private final ObservableList<Vente> ventesValides = FXCollections.observableArrayList();
    private final List<Vente> ventesInvalides = new ArrayList<>();

    private void loadCsvFromFile(File file) {
        data.clear();
        ventesValides.clear();
        ventesInvalides.clear();

        try (BufferedReader reader = Files.newBufferedReader(file.toPath())) {
            String headerLine = reader.readLine();
            String[] headers = headerLine.split(",");

            if (headers.length != 7 || !Utils.validateHeaders(headers)) {
                Utils.showAlert(Alert.AlertType.ERROR, "Please Analyze Anomalies", "/resources/error.png");
                return;
            }

            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",");
                if (fields.length != 7) continue;

                try {
                    int id = Integer.parseInt(fields[0]);
                    String saleDate = fields[1];
                    String product = fields[2];
                    String category = fields[3];
                    int quantity = Integer.parseInt(fields[4]);
                    double unitPrice = Double.parseDouble(fields[5]);
                    double total = Double.parseDouble(fields[6]);

                    Vente v = new Vente(id, saleDate, product, category, quantity, unitPrice, total);

                    if (Utils.isValidVente(v)) {
                        ventesValides.add(v);
                    } else {
                        v.recalculateTotal();
                        ventesInvalides.add(v);
                    }

                } catch (NumberFormatException e) {
                    // Skip malformed rows silently
                }
            }

            // Ajout des données à l'ObservableList principale
            data.setAll(ventesValides);
            //data.addAll(ventesInvalides);
            
            // Calcul du taux d'anomalies
            int totalRows = ventesValides.size() + ventesInvalides.size();
            double anomalyRate = (totalRows == 0) ? 0 : ((double) ventesInvalides.size() / totalRows) * 100;
            LoadDataAnomalyRate.setText(String.format("%.2f%%", anomalyRate));
            
            // Important : Associer les données à la TableView
            LoadCsvTableView.setItems(data);
            
            // Rafraîchir la TableView pour garantir l'affichage des nouvelles données
            LoadCsvTableView.refresh();
            populateScatterChartFromValidVentes(ventesValides);


        } catch (IOException e) {
            e.printStackTrace();
            Utils.showAlert(Alert.AlertType.ERROR, "Error loading CSV file: " + e.getMessage(), "/resources/error.png");
        }
    }

    @FXML
    public void handleLoadCsvButton() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));

        File selectedFile = fileChooser.showOpenDialog(null);

        if (selectedFile != null) {
            loadCsvFromFile(selectedFile);
        }
    }

    @FXML
    public void handleSaveToDatabaseButton() throws ClassNotFoundException, SQLIntegrityConstraintViolationException {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation Message");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to save the data to the database?");
        String imagePath = "file:C:/Users/omara/Downloads/success.png";
        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        stage.getIcons().add(new Image(imagePath));

        ImageView icon = new ImageView(new Image(imagePath));
        icon.setFitHeight(48);
        icon.setFitWidth(48);
        alert.setGraphic(icon);

        Optional<ButtonType> option = alert.showAndWait();
        if (option.isPresent() && option.get().equals(ButtonType.OK)) {
            for (Vente record : ventesValides){
                if (!Crud.saveSaleRecordToDatabase(record)) {
                    Utils.showAlert(Alert.AlertType.ERROR, "Please Analyze Anomalies", "/resources/error.png");
                }
            }
            ventesValides.clear();
            data.clear();
            int totalRows = ventesValides.size() + ventesInvalides.size();
            double anomalyRate = (totalRows == 0) ? 0 : ((double) ventesInvalides.size() / totalRows) * 100;
            LoadDataAnomalyRate.setText(String.format("%.2f%%", anomalyRate));
            populateScatterChartFromValidVentes(ventesValides);
        }
    }

    private boolean isUpdatebtn = false;
    @FXML
    public void handleShowInvalidData() {
        if (isUpdatebtn) {
            data.setAll(ventesValides);
            AnalyzeAnomaliesBtn.setText("Analyze anomalies");
            isUpdatebtn = false;
        } else {
            data.setAll(ventesInvalides);
            AnalyzeAnomaliesBtn.setText("Check Update");
            isUpdatebtn = true;
        }
        
        // Assurez-vous que les données sont correctement liées à la TableView
        LoadCsvTableView.setItems(data);
        
        // Rafraîchir la vue pour refléter les changements
        LoadCsvTableView.refresh();
    }


    private void revalidateAndUpdateLists(Vente vente) {
        boolean isValid = Utils.isValidVente(vente);

        ventesValides.remove(vente);
        ventesInvalides.remove(vente);

        if (isValid) {
            ventesValides.add(vente);
        } else {
            ventesInvalides.add(vente);
        }
        int totalRows = ventesValides.size() + ventesInvalides.size();
        double anomalyRate = (totalRows == 0) ? 0 : ((double) ventesInvalides.size() / totalRows) * 100;
        LoadDataAnomalyRate.setText(String.format("%.2f%%", anomalyRate));
        //data.setAll(ventesValides);
        //data.addAll(ventesInvalides);
        LoadCsvTableView.refresh();
    }

    private void makeLoadCsvTableEditable() {
        LoadCsvTableView.setEditable(true);

        // Converters sécurisés pour Integer et Double
        IntegerStringConverter safeIntegerConverter = new IntegerStringConverter() {
            @Override
            public Integer fromString(String value) {
                try {
                    return super.fromString(value.trim());
                } catch (NumberFormatException e) {
                    Platform.runLater(() ->
                        Utils.showAlert(Alert.AlertType.ERROR,
                            "Invalid integer value. Please enter a valid integer.",
                            "/resources/error.png"));
                    return null; // ou une valeur par défaut, si nécessaire
                }
            }
        };

        DoubleStringConverter safeDoubleConverter = new DoubleStringConverter() {
            @Override
            public Double fromString(String value) {
                try {
                    return super.fromString(value.trim());
                } catch (NumberFormatException e) {
                    Platform.runLater(() ->
                        Utils.showAlert(Alert.AlertType.ERROR,
                            "Invalid decimal value. Please enter a valid number.",
                            "/resources/error.png"));
                    return null;
                }
            }
        };

        // Application des CellFactories avec validation sécurisée
        LoadCsv_ID.setCellFactory(TextFieldTableCell.forTableColumn(safeIntegerConverter));
        LoadCsv_SaleDate.setCellFactory(TextFieldTableCell.forTableColumn());
        LoadCsv_Product.setCellFactory(TextFieldTableCell.forTableColumn());
        LoadCsv_Category.setCellFactory(TextFieldTableCell.forTableColumn());
        LoadCsv_Quantity.setCellFactory(TextFieldTableCell.forTableColumn(safeIntegerConverter));
        LoadCsv_UnitPrice.setCellFactory(TextFieldTableCell.forTableColumn(safeDoubleConverter));
        LoadCsv_Total.setCellFactory(TextFieldTableCell.forTableColumn(safeDoubleConverter));

        // Gestion des modifications des cellules
        LoadCsv_ID.setOnEditCommit(e -> {
            if (e.getNewValue() != null) {
                e.getRowValue().setId(e.getNewValue());
                revalidateAndUpdateLists(e.getRowValue());
            }
            LoadCsvTableView.refresh();
            refresh();
        });

        LoadCsv_SaleDate.setOnEditCommit(e -> {
            String newDate = e.getNewValue();
            // Validation de la date de vente
            if (Utils.isValidDate(newDate)) {
                e.getRowValue().setSaleDate(newDate);
                revalidateAndUpdateLists(e.getRowValue());
            } else {
                Platform.runLater(() ->
                    Utils.showAlert(Alert.AlertType.ERROR,
                        "Invalid sale date. Please enter a valid date.",
                        "/resources/error.png"));
                // Rétablir la valeur précédente si la date est invalide
                e.getRowValue().setSaleDate(e.getOldValue());
                LoadCsvTableView.refresh();
            }
            refresh();
        });

        LoadCsv_Product.setOnEditCommit(e -> {
            String newValue = e.getNewValue();
            if (newValue != null && !newValue.trim().isEmpty()) {
                e.getRowValue().setProduct(newValue);
                revalidateAndUpdateLists(e.getRowValue());
            } else {
                Platform.runLater(() ->
                    Utils.showAlert(Alert.AlertType.ERROR,
                        "Invalid product name. Please enter a valid product name.",
                        "/resources/error.png"));
                e.getRowValue().setProduct(e.getOldValue());
                LoadCsvTableView.refresh();
            }
            refresh();
        });

        LoadCsv_Category.setOnEditCommit(e -> {
            String newValue = e.getNewValue();
            if (newValue != null && !newValue.trim().isEmpty()) {
                // Vérification de la validité de la catégorie
                if (Utils.isValidCategory(newValue)) {
                    e.getRowValue().setCategory(newValue);
                    revalidateAndUpdateLists(e.getRowValue());
                } else {
                    Platform.runLater(() ->
                        Utils.showAlert(Alert.AlertType.ERROR,
                            "Invalid category. Please enter a valid category.",
                            "/resources/error.png"));
                    e.getRowValue().setCategory(e.getOldValue());
                    LoadCsvTableView.refresh();
                }
            } else {
                Platform.runLater(() ->
                    Utils.showAlert(Alert.AlertType.ERROR,
                        "Invalid category. Please enter a valid category.",
                        "/resources/error.png"));
                e.getRowValue().setCategory(e.getOldValue());
                LoadCsvTableView.refresh();
            }
            refresh();
        });


        LoadCsv_Quantity.setOnEditCommit(e -> {
            Integer newValue = e.getNewValue();
            if (newValue != null && newValue > 0) {
                e.getRowValue().setQuantity(newValue);
                e.getRowValue().recalculateTotal();
                revalidateAndUpdateLists(e.getRowValue());
            } else {
                Platform.runLater(() ->
                    Utils.showAlert(Alert.AlertType.ERROR,
                        "Invalid quantity. Please enter a positive integer.",
                        "/resources/error.png"));
                e.getRowValue().setQuantity(e.getOldValue());
                LoadCsvTableView.refresh();
            }
            refresh();
        });

        LoadCsv_UnitPrice.setOnEditCommit(e -> {
            Double newValue = e.getNewValue();
            if (newValue != null && newValue > 0) {
                e.getRowValue().setUnitPrice(newValue);
                e.getRowValue().recalculateTotal();
                revalidateAndUpdateLists(e.getRowValue());
            } else {
                Platform.runLater(() ->
                    Utils.showAlert(Alert.AlertType.ERROR,
                        "Invalid unit price. Please enter a positive number.",
                        "/resources/error.png"));
                e.getRowValue().setUnitPrice(e.getOldValue());
                LoadCsvTableView.refresh();
            }
            refresh();
        });

        LoadCsv_Total.setOnEditCommit(e -> {
            Double newValue = e.getNewValue();
            if (newValue != null && newValue > 0) {
                e.getRowValue().setTotal(newValue);
                revalidateAndUpdateLists(e.getRowValue());
            } else {
                Platform.runLater(() ->
                    Utils.showAlert(Alert.AlertType.ERROR,
                        "Invalid total value. Please enter a positive number.",
                        "/resources/error.png"));
                e.getRowValue().setTotal(e.getOldValue());
                LoadCsvTableView.refresh();
            }
            refresh();
        });
    }


     
    public void switchForm(ActionEvent event) throws ClassNotFoundException {
        if (event.getSource() == HomeBtn) {
            Home_form.setVisible(true);
            LoadData_form.setVisible(false);
            AddSalesForm.setVisible(false);

            filtersButton();
        } else if (event.getSource() == LoadDataBtn) {
            Home_form.setVisible(false);
            LoadData_form.setVisible(true);
            AddSalesForm.setVisible(false);

        } else if (event.getSource() == AddSalesBtn) {
            Home_form.setVisible(false);
            LoadData_form.setVisible(false);
            AddSalesForm.setVisible(true);

        }
        else if (event.getSource() == ExportReportsBtn) {

        	ExportReport();
        }
        else {
            Home_form.setVisible(false);
            LoadData_form.setVisible(false);
        }
        
    }
    
    public void SwitchAddDelete(ActionEvent event) {
    	if (hyperlink.getText().equals("-Delete a Lead-"))
    	{
    		FILTERFORM2.setVisible(false);
    		ADDFORM.setVisible(false);
    		DELTEFORM.setVisible(true);
    		hyperlink.setText("-Add a Lead-");
    	}
    	else if (hyperlink.getText().equals("-Filter-")) {
    		ADDFORM.setVisible(false);
    		FILTERFORM2.setVisible(true);
    		DELTEFORM.setVisible(false);
    		hyperlink.setText("-Delete a Lead-");
    	}
    	else {
    		ADDFORM.setVisible(true);
    		DELTEFORM.setVisible(false);
    		FILTERFORM2.setVisible(false);
    		hyperlink.setText("-Filter-");
    	}
    	
    }
    
    public void filtersButton() throws ClassNotFoundException {
    	updateTotalSalesByCategory();
    	updateMonthlySalesTrend();
    	updateHomeTotalSales();
    	updateBestSellingProduct();
    	updateHomeTotalLeads();
    	updateHomeNumberofProducts();
    	updateBestSellingProductShare();
    }
    @FXML
    public void afficheVente() throws SQLException {

        String selectedCategory = FilterCategory2.getValue();
        LocalDate startDate = FilterStartDate2.getValue();
        LocalDate endDate = FilterEndDate2.getValue();

        VenteList = Crud.getAllVentes();


        ObservableList<Vente> filteredVentes = FXCollections.observableArrayList();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // Change ce format si nécessaire

        for (Vente v : VenteList) {

            LocalDate saleDate = null;
            try {
                saleDate = LocalDate.parse(v.getSaleDate(), formatter);
            } catch (Exception e) {

                continue;
            }

            boolean matchesCategory = (selectedCategory == null || v.getCategory().equals(selectedCategory));
            boolean matchesStartDate = (startDate == null || !saleDate.isBefore(startDate));
            boolean matchesEndDate = (endDate == null || !saleDate.isAfter(endDate));

            if ((matchesCategory || selectedCategory.equals("All Categories"))  && matchesStartDate && matchesEndDate) {
                filteredVentes.add(v);
            }
        }
        LoadDB.setItems(filteredVentes);
    }

    
    @FXML
    private void clearFields() {
    	AddProdName.clear();
    	AddCategory.setValue(null);
    	AddQuantity.clear();
    	AddUnitPrice.clear();
    	AddSaleDate.setValue(null);
    }
    public void addToDB() throws SQLException {
    	String produit = AddProdName.getText();
    	String categorie = AddCategory.getValue();
    	String quantiteStr = AddQuantity.getText();
    	String prixStr = AddUnitPrice.getText();
    	LocalDate dateVente = AddSaleDate.getValue();
    	
    	if (Utils.isValidInput(produit, categorie, quantiteStr, prixStr, dateVente)) {
    		int quantity  = Integer.parseInt(quantiteStr);
    		double prix = Double.parseDouble(prixStr);
    		Vente vente = new Vente(
                    -1,
                    dateVente.toString(),
                    produit,
                    categorie,
                    quantity,
                    prix,
                    quantity * prix
                );
    		if (Crud.ajouterVente(vente))
    			Utils.showAlert(Alert.AlertType.INFORMATION, "Lead added successfuly", "/resources/success.png");
    		else
    			Utils.showAlert(Alert.AlertType.ERROR, "Please Analyze Anomalies", "/resources/error.png");
    		afficheVente();
    		clearFields();
    	}
    }
    @FXML
    void DeleteVente(ActionEvent event) throws SQLException {
        String idStr = DeleteProdId.getText();
        String raisonSupp = DeleteWhy.getText();

        if (idStr == null || idStr.isEmpty() || raisonSupp == null || raisonSupp.trim().isEmpty()) {
            Utils.showAlert(Alert.AlertType.ERROR, "Please enter the Lead ID and the reason for deletion.", "/resources/error.png");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            Utils.showAlert(Alert.AlertType.ERROR, "Invalid ID format.", "/resources/error.png");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation Message");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to delete the lead with ID: " + id + " ?");

        String imagePath = "file:C:/Users/omara/Downloads/er.png";
        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        stage.getIcons().add(new Image(imagePath));
        ImageView icon = new ImageView(new Image(imagePath));
        icon.setFitHeight(48);
        icon.setFitWidth(48);
        alert.setGraphic(icon);

        Optional<ButtonType> confirm = alert.showAndWait();

        if (confirm.isPresent() && confirm.get() == ButtonType.OK) {
            try {
                ResultSet rs = Crud.getVenteById(id);
                if (!rs.next()) {
                    Utils.showAlert(Alert.AlertType.ERROR, "No lead found with this ID.", "/resources/error.png");
                    return;
                }

                // Extraire les données AVANT suppression
                int venteId = rs.getInt("id");
                Date dateVente = rs.getDate("sale_date");
                String produit = rs.getString("product");
                String categorie = rs.getString("category");
                int quantite = rs.getInt("quantity");
                int prixUnitaire = rs.getInt("unit_price");
                int total = rs.getInt("total");

                // Supprimer
                if (Crud.supprimerVente(id)) {
                    HistoriqueService.enregistrerLigneHistorique(
                        venteId, dateVente, produit, categorie, quantite, prixUnitaire, total, raisonSupp
                    );

                    Utils.showAlert(Alert.AlertType.INFORMATION, "Lead deleted successfully.", "/resources/success.png");
                    DeleteProdId.clear();
                    DeleteWhy.clear();
                } else {
                    Utils.showAlert(Alert.AlertType.ERROR, "Failed to delete lead.", "/resources/error.png");
                }
            } catch (SQLException e) {
                Utils.showAlert(Alert.AlertType.ERROR, "Database error: " + e.getMessage(), "/resources/error.png");
            }
            afficheVente();
        }
    }
    

    
    private void initializeTableView() throws SQLException {
        makeLoadCsvTableEditable();

        // Configuration de la première TableView (LoadDB)
        ID.setCellValueFactory(new PropertyValueFactory<>("id"));
        SaleDate.setCellValueFactory(new PropertyValueFactory<>("saleDate"));
        Product.setCellValueFactory(new PropertyValueFactory<>("product"));
        Category.setCellValueFactory(new PropertyValueFactory<>("category"));
        Quantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        UnitPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        Total.setCellValueFactory(new PropertyValueFactory<>("total"));

        // Configuration de la seconde TableView (LoadCsvTableView) - AJOUTÉ
        LoadCsv_ID.setCellValueFactory(new PropertyValueFactory<>("id"));
        LoadCsv_SaleDate.setCellValueFactory(new PropertyValueFactory<>("saleDate"));
        LoadCsv_Product.setCellValueFactory(new PropertyValueFactory<>("product"));
        LoadCsv_Category.setCellValueFactory(new PropertyValueFactory<>("category"));
        LoadCsv_Quantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        LoadCsv_UnitPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        LoadCsv_Total.setCellValueFactory(new PropertyValueFactory<>("total"));

        LoadDB.setEditable(true); // Enable cell editing

        // Custom converters with error handling for input
        IntegerStringConverter quantityConverter = new IntegerStringConverter() {
            @Override
            public Integer fromString(String value) {
                try {
                    return super.fromString(value);
                } catch (NumberFormatException e) {
                    Platform.runLater(() ->
                        Utils.showAlert(Alert.AlertType.ERROR,
                            "Invalid quantity. Please enter a positive integer.",
                            "/resources/error.png"));
                    return null;
                }
            }
        };

        DoubleStringConverter priceConverter = new DoubleStringConverter() {
            @Override
            public Double fromString(String value) {
                try {
                    return super.fromString(value);
                } catch (NumberFormatException e) {
                    Platform.runLater(() ->
                        Utils.showAlert(Alert.AlertType.ERROR,
                            "Invalid price. Please enter a valid number.",
                            "/resources/error.png"));
                    return null;
                }
            }
        };

        // Editing text fields (Product & Category)
        Product.setCellFactory(TextFieldTableCell.forTableColumn());
        Product.setOnEditCommit(event -> {
            Vente vente = event.getRowValue();
            String newProduct = event.getNewValue();
            if (newProduct != null && !newProduct.isEmpty()) {
                vente.setProduct(newProduct);
                Crud.modifierVente(vente);
            } else {
                Utils.showAlert(Alert.AlertType.ERROR, "Product name cannot be empty", "/resources/error.png");
            }
            LoadDB.refresh();
        });

        Category.setCellFactory(TextFieldTableCell.forTableColumn());
        Category.setOnEditCommit(event -> {
            Vente vente = event.getRowValue();
            String newCategory = event.getNewValue();
            if (newCategory != null && !newCategory.isEmpty() && Utils.isValidCategory(newCategory)) {
                vente.setCategory(newCategory);
                Crud.modifierVente(vente);
            } else {
                Utils.showAlert(Alert.AlertType.ERROR,
                    "Category must be one of the following: Electronics, Clothing, Food, Home, Beauty, Sport, IT, Office.",
                    "/resources/error.png");
            }
            LoadDB.refresh();
        });

        // Editing quantity
        Quantity.setCellFactory(TextFieldTableCell.forTableColumn(quantityConverter));
        Quantity.setOnEditCommit(event -> {
            Vente vente = event.getRowValue();
            Integer newQuantity = event.getNewValue();

            if (newQuantity != null && newQuantity > 0) {
                vente.setQuantity(newQuantity);
                vente.setTotal(newQuantity * vente.getUnitPrice());
                Crud.modifierVente(vente);
            } else {
                Utils.showAlert(Alert.AlertType.ERROR,
                    "Please enter a positive integer for quantity.",
                    "/resources/error.png");
            }
            LoadDB.refresh();
        });

        // Editing unit price
        UnitPrice.setCellFactory(TextFieldTableCell.forTableColumn(priceConverter));
        UnitPrice.setOnEditCommit(event -> {
            Vente vente = event.getRowValue();
            Double newUnitPrice = event.getNewValue();

            if (newUnitPrice != null && newUnitPrice > 0) {
                vente.setUnitPrice(newUnitPrice);
                vente.setTotal(vente.getQuantity() * newUnitPrice);
                Crud.modifierVente(vente);
            } else {
                Utils.showAlert(Alert.AlertType.ERROR,
                    "Unit price must be a positive number.",
                    "/resources/error.png");
            }
            LoadDB.refresh();
        });

        // Editing sale date
        SaleDate.setCellFactory(TextFieldTableCell.forTableColumn());
        SaleDate.setOnEditCommit(event -> {
            Vente vente = event.getRowValue();
            String newSaleDate = event.getNewValue();
            if (Utils.isValidDate(newSaleDate)) {
                vente.setSaleDate(newSaleDate);
                Crud.modifierVente(vente);
            } else {
                Utils.showAlert(Alert.AlertType.ERROR,
                    "Sale date must be within the last 3 years.",
                    "/resources/error.png");
            }
            LoadDB.refresh();
        });

        // Load data into tables
        LoadDB.setItems(Crud.getAllVentes());
        LoadCsvTableView.setItems(data); 
    }
    
    public void ExportReport() {
    	String chose = Utils.showExportOptions();
    	if (chose.equals("CSV"))
    		CSVExporter.exportObservableListToCsv(LoadDB);
    	else if ("PDF".equals(chose)) {
            try {
                PDFExporter exporter = new PDFExporter();
                exporter.generatePDF(HomeMonthlySalesTrend, BestSellingProductsShare, HomeTotalSalesByCategory  , HomeTotalSales.getText() , HomeBestSelling.getText(), HomeNumberofProducts.getText(), HomeTotalLeads.getText()); // passer les nodes
            } catch (IOException | DocumentException e) {
                e.printStackTrace();
            }}
    	else if (chose.equals("BOTH")) {
    		CSVExporter.exportObservableListToCsv(LoadDB);
    		try {
                PDFExporter exporter = new PDFExporter();
                exporter.generatePDF(HomeMonthlySalesTrend, BestSellingProductsShare, HomeTotalSalesByCategory  , HomeTotalSales.getText() , HomeBestSelling.getText(), HomeNumberofProducts.getText(), HomeTotalLeads.getText()); // passer les nodes
            } catch (IOException | DocumentException e) {
                e.printStackTrace();
            }
    	}
    	
    }
    
    private void initializeFilters() {
    	AddCategory.getItems().addAll("Electronique","Vêtements","Alimentation","Maison","Beauté","Sport","Informatique","Bureau");
    	FilterCategory2.getItems().addAll("All Categories","Electronique","Vêtements","Alimentation","Maison","Beauté","Sport","Informatique","Bureau");
        CategoryFiltre.getItems().addAll("All Categories","Electronique","Vêtements","Alimentation","Maison","Beauté","Sport","Informatique","Bureau");
        CategoryFiltre.setValue("All Categories");
        FilterCategory2.setValue("All Categories");
        AddCategory.setValue("Électronique");
        SalesCash.getItems().addAll("Quantity","Sales");
        SalesCash.setValue("Sales");
        StartTime.setPromptText("Start Date");
        EndTime.setPromptText("End Date");
    }
  
    @Override
    public void initialize(URL arg0, ResourceBundle arg1) {
        try {
			initializeTableView();
		} catch (SQLException e) {
			e.printStackTrace();
		}
        initializeFilters();
        try {
			filtersButton();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}
    }

}