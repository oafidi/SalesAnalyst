package services;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Node;
import javafx.scene.image.WritableImage;

import javax.imageio.ImageIO;
import java.awt.Desktop;
import java.awt.image.BufferedImage;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PDFExporter {

    // Define custom colors
    private static final BaseColor titleColor = new BaseColor(0, 102, 204); // Blue for the title
    private static final BaseColor subtitleColor = new BaseColor(255, 87, 34); // Orange for subtitles
    private static final BaseColor kpiLabelColor = new BaseColor(0, 153, 0); // Green for KPI labels
    private static final BaseColor kpiAnalysisColor = new BaseColor(0, 0, 0); // Black for KPI analysis

    public void generatePDF(Node chart1, Node chart2, Node chart3, String totalSales, String bestSelling, String numberOfProducts, String totalLeads) throws IOException, DocumentException {
    	 File folder = new File("VENTES_EXPORTED");
         if (!folder.exists()) folder.mkdir();

         int index = 1;
         File file;
         do {
             file = new File(folder, "Report_" + index + ".pdf");
             index++;
         } while (file.exists());

        // 1. Capture JavaFX charts as images
        WritableImage image1 = chart1.snapshot(null, null);
        WritableImage image2 = chart2.snapshot(null, null);
        WritableImage image3 = chart3.snapshot(null, null);

        BufferedImage buffered1 = SwingFXUtils.fromFXImage(image1, null);
        BufferedImage buffered2 = SwingFXUtils.fromFXImage(image2, null);
        BufferedImage buffered3 = SwingFXUtils.fromFXImage(image3, null);

        // 2. Create PDF document
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, new FileOutputStream(file));
        document.open();

        // Add company logo at the beginning
        try {
            String logoPath = "C:/logo.jpg";  // Replace with your actual path
            File logoFile = new File(logoPath);

            if (logoFile.exists()) {
                Image logo = Image.getInstance(logoFile.getAbsolutePath());
                logo.scaleToFit(100, 100);  // Scale the logo
                logo.setAlignment(Image.ALIGN_LEFT);
                document.add(logo);
            } else {
                System.err.println("Error: The logo could not be found at the specified location.");
            }
        } catch (Exception e) {
            System.err.println("Error loading the logo: " + e.getMessage());
        }

        // Add current date of the report
        Font dateFont = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL);
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy");
        String dateStr = "Report Date: " + dateFormat.format(new Date());
        document.add(new Paragraph(dateStr, dateFont));
        document.add(new Paragraph("\n")); // Add space

        // Title of the document
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, titleColor);
        document.add(new Paragraph("Charts and KPI Report", titleFont));
        document.add(new Paragraph("\n")); // Add space

        // Add the charts in the same row
        PdfPTable table = new PdfPTable(3); // 3 columns
        table.setWidthPercentage(100); // Set table width to 100%
        table.setSpacingBefore(10f);

        // Add first chart (BestSellingProductsShare)
        table.addCell(createChartCell(buffered1, "Chart 1: Monthly Sales Trends"));

        // Add second chart (HomeMonthlySalesTrend)
        table.addCell(createChartCell(buffered2, "Chart 2: Best Selling Products"));

        // Add third chart (HomeTotalSalesByCategory)
        table.addCell(createChartCell(buffered3, "Chart 3: Total Sales by Category"));

        document.add(table); // Add the table of charts
        document.add(new Paragraph("\n")); // Add space after charts

        // KPIs Section
        Font kpiSectionFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, subtitleColor);
        document.add(new Paragraph("KPIs (Key Performance Indicators)", kpiSectionFont));
        document.add(new Paragraph("\n"));

        // Fetch KPIs and analyses from the database (Here, we simulate it)
        document.add(createKPIParagraph("Total Sales: " + totalSales, 
            "Total sales reached " + totalSales + ". This reflects the overall performance of your business. " +
            "This trend indicates that your marketing efforts and sales strategy are starting to pay off."));

        document.add(createKPIParagraph("Best Selling Product: " + bestSelling, 
            "The best-selling product is " + bestSelling + ". This represents the trend of popular products. " +
            "It may be wise to boost the promotion of this product to capitalize on the demand and attract more customers in the same category."));

        document.add(createKPIParagraph("Number of Products: " + numberOfProducts, 
            "The total number of products is " + numberOfProducts + ". This shows the diversity of the offering. " +
            "However, streamlining our product portfolio could improve profitability by eliminating low-performing products."));

        document.add(createKPIParagraph("Total Leads: " + totalLeads, 
            "The total number of leads is " + totalLeads + ". This reflects the interest in your products/services. " +
            "However, the lead conversion rate is below average. Additional investment in lead nurturing could improve this rate and increase sales."));

        // Add footer with admin signature
        Font footerFont = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL);
        String adminSignature = "\nBest regards";
        document.add(new Paragraph(adminSignature, footerFont));

        // Close document
        document.close();

        // Open PDF after creation
        Desktop.getDesktop().open(file);
    }

    private PdfPCell createChartCell(BufferedImage bufferedImage, String title) throws IOException, DocumentException {
        // Convert BufferedImage to byte[]
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(bufferedImage, "png", baos);
        baos.flush();
        byte[] imageBytes = baos.toByteArray();
        baos.close();

        // Create Image from bytes
        Image image = Image.getInstance(imageBytes);
        
        // Vérifiez si le graphique est le troisième (celui qui doit être plus petit)
        if (title.equals("Chart 3: Total Sales by Category")) {
            // Réduire la taille du troisième graphique par rapport aux autres
            image.scaleToFit(PageSize.A4.getWidth() / 4 - 10, PageSize.A4.getHeight() / 4); // Plus petit que les autres
        } else {
            image.scaleToFit(PageSize.A4.getWidth() / 3 - 10, PageSize.A4.getHeight() / 3);  // Taille normale pour les autres graphiques
        }
        
        image.setAlignment(Image.ALIGN_CENTER);

        // Create a PdfPCell to hold the image and title
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(5);

        // Reduire la taille du titre du graphique
        Font chartTitleFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, subtitleColor);  // Taille plus petite pour le titre
        Paragraph chartTitle = new Paragraph(title, chartTitleFont);
        chartTitle.setAlignment(Element.ALIGN_CENTER);

        // Ajouter un peu d'espace avant l'image (éloigner le titre de l'image)
        chartTitle.setSpacingAfter(5f);  // Ajouter un peu d'espace après le titre avant l'image

        // Add title and image to cell
        cell.addElement(chartTitle);
        cell.addElement(image);

        return cell;
    }


    private Paragraph createKPIParagraph(String kpiLabel, String analysisText) {
        // Define font styles for the KPI label and analysis text
        Font kpiLabelFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, kpiLabelColor);
        Font kpiAnalysisFont = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, kpiAnalysisColor);

        // Create a paragraph for the KPI label
        Paragraph kpiParagraph = new Paragraph(kpiLabel, kpiLabelFont);
        
        // Add the analysis under the KPI label
        Paragraph analysisParagraph = new Paragraph(analysisText, kpiAnalysisFont);
        analysisParagraph.setIndentationLeft(20);  // Indent the analysis for better readability
        
        // Add both the label and analysis to the document
        kpiParagraph.add(analysisParagraph);
        return kpiParagraph;
    }
}
