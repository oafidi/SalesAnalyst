package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class DashboardKPIS {

	public int getTotalLeads(String categoryFilter, LocalDate startDate, LocalDate endDate) throws ClassNotFoundException
	{
        StringBuilder queryBuilder = new StringBuilder();
        int totalLeads = 0;
        int paramIndex = 1;
        
        queryBuilder.append("SELECT SUM(quantity) AS total_leads FROM sales WHERE 1=1 ");

        if (!"All Categories".equals(categoryFilter)) {
            queryBuilder.append("AND category = ? ");
        }
        if (startDate != null) {
            queryBuilder.append("AND sale_date >= ? ");
        }
        if (endDate != null) {
            queryBuilder.append("AND sale_date <= ? ");
        }
        try (Connection connection = Database.connectDB();
             PreparedStatement preparedStatement = connection.prepareStatement(queryBuilder.toString())) 
        {
            if (!"All Categories".equals(categoryFilter)) {
                preparedStatement.setString(paramIndex++, categoryFilter);
            }
            if (startDate != null) {
                preparedStatement.setDate(paramIndex++, java.sql.Date.valueOf(startDate));
            }
            if (endDate != null) {
                preparedStatement.setDate(paramIndex++, java.sql.Date.valueOf(endDate));
            }
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    totalLeads = resultSet.getInt("total_leads");
                }
            }
        } 
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        return totalLeads;
    }
	
	public static class BestSellingResult
	{
	        public String product;
	        public double totalMetric;

	        public BestSellingResult(String product, double totalMetric) {
	            this.product = product;
	            this.totalMetric = totalMetric;
	        }
	}

	public BestSellingResult getBestSellingProduct(String categoryFilter, String salesCashValue, LocalDate startDate, LocalDate endDate) throws ClassNotFoundException
	{
	        StringBuilder queryBuilder = new StringBuilder();
	        queryBuilder.append("SELECT product, ");

	        if ("Sales".equals(salesCashValue)) {
	            queryBuilder.append("SUM(total) AS total_metric ");
	        } else {
	            queryBuilder.append("SUM(quantity) AS total_metric ");
	        }

	        queryBuilder.append("FROM sales WHERE 1=1 ");

	        if (!"All Categories".equals(categoryFilter)) {
	            queryBuilder.append("AND category = ? ");
	        }
	        if (startDate != null) {
	            queryBuilder.append("AND sale_date >= ? ");
	        }
	        if (endDate != null) {
	            queryBuilder.append("AND sale_date <= ? ");
	        }

	        queryBuilder.append("GROUP BY product ORDER BY total_metric DESC LIMIT 1");

	        try (Connection connection = Database.connectDB();
	             PreparedStatement preparedStatement = connection.prepareStatement(queryBuilder.toString())) {

	            int paramIndex = 1;
	            if (!"All Categories".equals(categoryFilter)) {
	                preparedStatement.setString(paramIndex++, categoryFilter);
	            }
	            if (startDate != null) {
	                preparedStatement.setDate(paramIndex++, java.sql.Date.valueOf(startDate));
	            }
	            if (endDate != null) {
	                preparedStatement.setDate(paramIndex++, java.sql.Date.valueOf(endDate));
	            }

	            try (ResultSet resultSet = preparedStatement.executeQuery()) {
	                if (resultSet.next()) {
	                    String product = resultSet.getString("product");
	                    double metric = resultSet.getDouble("total_metric");
	                    return new BestSellingResult(product, metric);
	                }
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }

	        return new BestSellingResult("No One", 0.0);
	 }

	 public double getTotalSales(String categoryFilter, LocalDate startDate, LocalDate endDate) throws ClassNotFoundException {
	        StringBuilder queryBuilder = new StringBuilder();
	        queryBuilder.append("SELECT SUM(total) AS total_sales FROM sales WHERE 1=1 ");

	        if (!"All Categories".equals(categoryFilter)) {
	            queryBuilder.append("AND category = ? ");
	        }
	        if (startDate != null) {
	            queryBuilder.append("AND sale_date >= ? ");
	        }
	        if (endDate != null) {
	            queryBuilder.append("AND sale_date <= ? ");
	        }

	        double totalSales = 0.0;

	        try (Connection connection = Database.connectDB();
	             PreparedStatement preparedStatement = connection.prepareStatement(queryBuilder.toString())) {

	            int paramIndex = 1;

	            if (!"All Categories".equals(categoryFilter)) {
	                preparedStatement.setString(paramIndex++, categoryFilter);
	            }

	            if (startDate != null) {
	                preparedStatement.setDate(paramIndex++, java.sql.Date.valueOf(startDate));
	            }

	            if (endDate != null) {
	                preparedStatement.setDate(paramIndex++, java.sql.Date.valueOf(endDate));
	            }

	            try (ResultSet resultSet = preparedStatement.executeQuery()) {
	                if (resultSet.next()) {
	                    totalSales = resultSet.getDouble("total_sales");
	                }
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }

	        return totalSales;
	}
	
	 public int getNumberOfProducts(String categoryFilter) throws ClassNotFoundException
	 {
		    String query;
		    int totalProducts = 0;
		    
		    if ("All Categories".equals(categoryFilter))
		        query = "SELECT COUNT(DISTINCT product) AS total_products FROM sales";
		    else
		        query = "SELECT COUNT(DISTINCT product) AS total_products FROM sales WHERE category = ?";
		    try (Connection connection = Database.connectDB();
		         PreparedStatement preparedStatement = connection.prepareStatement(query)) {

		        if (!"All Categories".equals(categoryFilter))
		            preparedStatement.setString(1, categoryFilter);
		        try (ResultSet resultSet = preparedStatement.executeQuery())
		        {
		            if (resultSet.next())
		                totalProducts = resultSet.getInt("total_products");
		        }
		    } 
		    catch (SQLException e) {
		        e.printStackTrace();
		    }
		    
		    return totalProducts;
	}
	 
	public DashboardKPIS() {
		super();
	}

}