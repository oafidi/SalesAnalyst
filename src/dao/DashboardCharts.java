package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.MonthlySalesStat;
import model.ProductStat;
import model.SalesData;

public class DashboardCharts {
	
	public List<ProductStat> getBestSellingProducts(String category, String salesCashValue, LocalDate startDate, LocalDate endDate, String order) throws SQLException, ClassNotFoundException {
        
		List<ProductStat> resultList = new ArrayList<>();
        StringBuilder queryBuilder = new StringBuilder();
        
        queryBuilder.append("SELECT product, ");
        if ("Sales".equals(salesCashValue))
            queryBuilder.append("SUM(total) AS total_sales ");
        else
            queryBuilder.append("SUM(quantity) AS total_quantity ");
        queryBuilder.append("FROM sales WHERE 1=1 ");
        if (!"All Categories".equals(category))
            queryBuilder.append("AND category = ? ");
        if (startDate != null)
            queryBuilder.append("AND sale_date >= ? ");
        if (endDate != null)
            queryBuilder.append("AND sale_date <= ? ");
        queryBuilder.append("GROUP BY product ORDER BY ");
        queryBuilder.append("Sales".equals(salesCashValue) ? "total_sales " : "total_quantity ");
        queryBuilder.append(order).append(" LIMIT 5");

        try (Connection conn = Database.connectDB();
             PreparedStatement stmt = conn.prepareStatement(queryBuilder.toString())) {

            int index = 1;
            if (!"All Categories".equals(category))
                stmt.setString(index++, category);
            if (startDate != null)
                stmt.setDate(index++, java.sql.Date.valueOf(startDate));
            if (endDate != null)
                stmt.setDate(index++, java.sql.Date.valueOf(endDate));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next())
                {
                    String product = rs.getString("product");
                    double value = "Sales".equals(salesCashValue) ? rs.getDouble("total_sales") : rs.getInt("total_quantity");
                    resultList.add(new ProductStat(product, value));
                }
            }
        }
        return resultList;
    }
	
	public List<MonthlySalesStat> getMonthlySalesTrend(String category, String salesCashValue, LocalDate startDate, LocalDate endDate) throws SQLException, ClassNotFoundException {
        
		List<MonthlySalesStat> results = new ArrayList<>();
        StringBuilder queryBuilder = new StringBuilder();
        
        queryBuilder.append("SELECT MONTH(sale_date) AS month_number, ")
                    .append("MONTHNAME(sale_date) AS month_name, ");
        if ("Sales".equals(salesCashValue))
            queryBuilder.append("SUM(total) AS monthly_sales ");
        else
            queryBuilder.append("SUM(quantity) AS monthly_sales ");
        queryBuilder.append("FROM sales WHERE 1=1 ");
        if (!"All Categories".equals(category))
            queryBuilder.append("AND category = ? ");
        if (startDate != null)
            queryBuilder.append("AND sale_date >= ? ");
        if (endDate != null)
            queryBuilder.append("AND sale_date <= ? ");
        queryBuilder.append("GROUP BY month_number, month_name ")
                    .append("ORDER BY month_number;");

        try (Connection conn = Database.connectDB();
             PreparedStatement stmt = conn.prepareStatement(queryBuilder.toString())) {

            int index = 1;
            if (!"All Categories".equals(category))
                stmt.setString(index++, category);
            if (startDate != null)
                stmt.setDate(index++, Date.valueOf(startDate));
            if (endDate != null)
                stmt.setDate(index++, Date.valueOf(endDate));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String monthName = rs.getString("month_name");
                    double monthlySales = rs.getDouble("monthly_sales");

                    results.add(new MonthlySalesStat(monthName, monthlySales));
                }
            }
        }
        return results;
    }
	
    public static List<SalesData> getTotalSalesByCategoryOrProduct(
            String categoryFilter, String salesCashValue, LocalDate startDate, LocalDate endDate) throws SQLException, ClassNotFoundException {

        List<SalesData> salesList = new ArrayList<>();
        StringBuilder queryBuilder = new StringBuilder();

        if (!categoryFilter.equals("All Categories"))
            queryBuilder.append("SELECT product, ");
        else
            queryBuilder.append("SELECT category, ");
        if (salesCashValue.equals("Sales"))
            queryBuilder.append("SUM(total) AS total_sales ");
        else
            queryBuilder.append("SUM(quantity) AS total_sales ");
        queryBuilder.append("FROM sales WHERE 1=1 ");
        if (!categoryFilter.equals("All Categories"))
            queryBuilder.append("AND category = ? ");
        if (startDate != null)
            queryBuilder.append("AND sale_date >= ? ");
        if (endDate != null)
            queryBuilder.append("AND sale_date <= ? ");
        if (!categoryFilter.equals("All Categories"))
            queryBuilder.append("GROUP BY product ORDER BY total_sales");
        else
            queryBuilder.append("GROUP BY category ORDER BY total_sales");
        try (Connection connection = Database.connectDB();
             PreparedStatement preparedStatement = connection.prepareStatement(queryBuilder.toString())) {

            int paramIndex = 1;
            if (!categoryFilter.equals("All Categories"))
                preparedStatement.setString(paramIndex++, categoryFilter);
            if (startDate != null)
                preparedStatement.setDate(paramIndex++, java.sql.Date.valueOf(startDate));
            if (endDate != null)
                preparedStatement.setDate(paramIndex++, java.sql.Date.valueOf(endDate));
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    String label = !categoryFilter.equals("All Categories")
                            ? resultSet.getString("product")
                            : resultSet.getString("category");
                    double totalSales = resultSet.getDouble("total_sales");
                    salesList.add(new SalesData(label, totalSales));
                }
            }
        }
        return salesList;
    }

	public DashboardCharts() {
		super();
	}
}
