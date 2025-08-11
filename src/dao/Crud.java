package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Vente;

public class Crud {
	public static ObservableList<Vente> getAllVentes() throws SQLException {
        ObservableList<Vente> ventes = FXCollections.observableArrayList();
        String sql = "SELECT * FROM sales";

        try (Connection conn = Database.connectDB();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                ventes.add(new Vente(
                        rs.getInt("id"),
                        rs.getString("sale_date"),
                        rs.getString("product"),
                        rs.getString("category"),
                        rs.getInt("quantity"),
                        rs.getDouble("unit_price"),
                        rs.getDouble("total")
                ));
            }
        return ventes;
    }}
	
	public static boolean ajouterVente(Vente vente) {
	    String sql = "INSERT INTO sales (sale_date, product, category, quantity, unit_price, total) VALUES (?, ?, ?, ?, ?, ?)";

	    try (Connection conn = Database.connectDB();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setDate(1, Date.valueOf(vente.getSaleDate()));
	        stmt.setString(2, vente.getProduct());
	        stmt.setString(3, vente.getCategory());
	        stmt.setInt(4, vente.getQuantity());
	        stmt.setDouble(5, vente.getUnitPrice());
	        stmt.setDouble(6, vente.getTotal());
	        stmt.executeUpdate();
	        return true;

	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    }
	}
	
    public static boolean supprimerVente(int id) {
        String sql = "DELETE FROM sales WHERE id = ?";
        try (Connection conn = Database.connectDB()) {
        	PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Erreur suppression: " + e.getMessage());
            return false;
        }
    }
    
    public static boolean modifierVente(Vente vente) {
        String sql = "UPDATE sales SET sale_date = ?, product = ?, category = ?, quantity = ?, unit_price = ?, total = ? WHERE id = ?";
        try (Connection conn = Database.connectDB();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(vente.getSaleDate()));
            stmt.setString(2, vente.getProduct());
            stmt.setString(3, vente.getCategory());
            stmt.setInt(4, vente.getQuantity());
            stmt.setDouble(5, vente.getUnitPrice());
            stmt.setDouble(6, vente.getTotal());
            stmt.setInt(7, vente.getId());

            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static ResultSet getVenteById(int id) throws SQLException {
        String sql = "SELECT * FROM sales WHERE id = ?";
        Connection conn = Database.connectDB();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, id);
        return stmt.executeQuery();
    }
    
    public static boolean saveSaleRecordToDatabase(Vente record) throws ClassNotFoundException, SQLIntegrityConstraintViolationException {
        String query = "INSERT INTO sales (sale_date, product, category, quantity, unit_price, total) " +
                       "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = Database.connectDB();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, record.getSaleDate());
            preparedStatement.setString(2, record.getProduct());
            preparedStatement.setString(3, record.getCategory());
            preparedStatement.setInt(4, record.getQuantity());
            preparedStatement.setDouble(5, record.getUnitPrice());
            preparedStatement.setDouble(6, record.getTotal());

            preparedStatement.executeUpdate();
            System.out.println("Record saved to database");

        } catch (SQLException e) {
        		System.err.println(e.getMessage());
                return false;  
        }
        return true;
    }
    
}
