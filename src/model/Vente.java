package model;

public class Vente {
    private int id;
    private String saleDate;
    private String product;
    private String category;
    private int quantity;
    private double unitPrice;
    private double total;

    public Vente(int id, String saleDate, String product, String category, int quantity, double unitPrice, double total) {
        this.id = id;
        this.saleDate = saleDate;
        this.product = product;
        this.category = category;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.total = total;
    }

    // Getters
    public int getId() { return id; }
    public String getSaleDate() { return saleDate; }
    public String getProduct() { return product; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public double getTotal() { return total; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setSaleDate(String saleDate) { this.saleDate = saleDate; }
    public void setProduct(String product) { this.product = product; }
    public void setCategory(String category) { this.category = category; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
    public void setTotal(double total) { this.total = total; }
    
    public void recalculateTotal() {
        this.total = this.quantity * this.unitPrice;
    }
}
