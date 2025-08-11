package model;

public class ProductStat {
	private String product;
    private double value;

    public ProductStat(String product, double value) {
        this.product = product;
        this.value = value;
    }

    public String getProduct() {
        return product;
    }

    public double getValue() {
        return value;
    }

    @Override
    public String toString() {
        return product + ": " + value;
    }
}
