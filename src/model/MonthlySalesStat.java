package model;

public class MonthlySalesStat {
	private String monthName;
    private double monthlySales;

    public MonthlySalesStat(String monthName, double monthlySales) {
        this.monthName = monthName;
        this.monthlySales = monthlySales;
    }

    public String getMonthName() {
        return monthName;
    }

    public double getMonthlySales() {
        return monthlySales;
    }
}
