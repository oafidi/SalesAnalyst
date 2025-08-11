package model;

public class SalesData {
	private String label;
    private double totalSales;

    public SalesData(String label, double totalSales) {
        this.label = label;
        this.totalSales = totalSales;
    }

    public String getLabel() {
        return label;
    }

    public double getTotalSales() {
        return totalSales;
    }
}
