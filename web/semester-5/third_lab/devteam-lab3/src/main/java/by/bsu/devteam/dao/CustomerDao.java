package by.bsu.devteam.dao;

import by.bsu.devteam.connector.JdbcConnector;
import by.bsu.devteam.entity.Customer;
import by.bsu.devteam.exception.SqlExecutionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerDao {

    private static final String SQL_FIND_ALL =
            "SELECT id, name, contact_info FROM customer ORDER BY id";

    private static final String SQL_FIND_BY_ID =
            "SELECT id, name, contact_info FROM customer WHERE id = ?";

    private static final String SQL_INSERT =
            "INSERT INTO customer (name, contact_info) VALUES (?, ?)";

    public List<Customer> findAll() {
        List<Customer> result = new ArrayList<>();
        try (Connection conn = JdbcConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при получении списка заказчиков", e);
        }
        return result;
    }

    public Optional<Customer> findById(int id) {
        try (Connection conn = JdbcConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при поиске заказчика id=" + id, e);
        }
        return Optional.empty();
    }

    public int insert(Customer customer) {
        try (Connection conn = JdbcConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, customer.getName());
            ps.setString(2, customer.getContactInfo());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    customer.setId(id);
                    return id;
                }
            }
            throw new SqlExecutionException("Не удалось получить сгенерированный id заказчика");
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при добавлении заказчика", e);
        }
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("contact_info")
        );
    }
}