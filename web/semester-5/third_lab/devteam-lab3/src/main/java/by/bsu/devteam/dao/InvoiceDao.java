package by.bsu.devteam.dao;

import by.bsu.devteam.connector.JdbcConnector;
import by.bsu.devteam.entity.Invoice;
import by.bsu.devteam.exception.SqlExecutionException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InvoiceDao {

    private static final String SQL_FIND_ALL =
            "SELECT id, project_id, amount, paid FROM invoice ORDER BY id";

    private static final String SQL_FIND_BY_ID =
            "SELECT id, project_id, amount, paid FROM invoice WHERE id = ?";

    private static final String SQL_FIND_BY_PROJECT =
            "SELECT id, project_id, amount, paid FROM invoice WHERE project_id = ?";

    private static final String SQL_FIND_UNPAID =
            "SELECT id, project_id, amount, paid FROM invoice WHERE paid = FALSE ORDER BY id";

    private static final String SQL_INSERT =
            "INSERT INTO invoice (project_id, amount, paid) VALUES (?, ?, ?)";

    private static final String SQL_MARK_PAID =
            "UPDATE invoice SET paid = TRUE WHERE id = ?";

    public List<Invoice> findAll() {
        return queryList(SQL_FIND_ALL);
    }

    public List<Invoice> findUnpaid() {
        return queryList(SQL_FIND_UNPAID);
    }

    public List<Invoice> findByProject(int projectId) {
        List<Invoice> list = new ArrayList<>();
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_PROJECT)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при получении счетов проекта id=" + projectId, e);
        }
        return list;
    }

    public Optional<Invoice> findById(int id) {
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при поиске счёта id=" + id, e);
        }
        return Optional.empty();
    }

    public int insert(Invoice inv) {
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, inv.getProjectId());
            ps.setBigDecimal(2, inv.getAmount());
            ps.setBoolean(3, inv.isPaid());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    inv.setId(id);
                    return id;
                }
            }
            throw new SqlExecutionException("Не удалось получить id счёта");
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при добавлении счёта", e);
        }
    }

    public boolean markPaid(int invoiceId) {
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_MARK_PAID)) {
            ps.setInt(1, invoiceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при оплате счёта id=" + invoiceId, e);
        }
    }

    private List<Invoice> queryList(String sql) {
        List<Invoice> list = new ArrayList<>();
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при получении списка счетов", e);
        }
        return list;
    }

    private Invoice mapRow(ResultSet rs) throws SQLException {
        return new Invoice(
                rs.getInt("id"),
                rs.getInt("project_id"),
                rs.getBigDecimal("amount"),
                rs.getBoolean("paid")
        );
    }
}