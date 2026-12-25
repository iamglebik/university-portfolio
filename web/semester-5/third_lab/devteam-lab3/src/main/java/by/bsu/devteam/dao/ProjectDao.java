package by.bsu.devteam.dao;

import by.bsu.devteam.connector.JdbcConnector;
import by.bsu.devteam.entity.Project;
import by.bsu.devteam.exception.SqlExecutionException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProjectDao {

    private static final String SQL_FIND_ALL =
            "SELECT id, tech_task_id, cost, created_at FROM project ORDER BY id";

    private static final String SQL_FIND_BY_ID =
            "SELECT id, tech_task_id, cost, created_at FROM project WHERE id = ?";

    private static final String SQL_FIND_BY_CUSTOMER =
            "SELECT p.id, p.tech_task_id, p.cost, p.created_at " +
                    "FROM project p " +
                    "JOIN tech_task tt ON tt.id = p.tech_task_id " +
                    "WHERE tt.customer_id = ? " +
                    "ORDER BY p.id";

    private static final String SQL_INSERT =
            "INSERT INTO project (tech_task_id, cost, created_at) VALUES (?, ?, ?)";

    public List<Project> findAll() {
        List<Project> list = new ArrayList<>();
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при получении списка проектов", e);
        }
        return list;
    }

    public Optional<Project> findById(int id) {
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при поиске проекта id=" + id, e);
        }
        return Optional.empty();
    }

    public List<Project> findByCustomer(int customerId) {
        List<Project> list = new ArrayList<>();
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_CUSTOMER)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при получении проектов заказчика id=" + customerId, e);
        }
        return list;
    }

    public int insert(Project p) {
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getTechTaskId());
            ps.setBigDecimal(2, p.getCost());
            ps.setDate(3, Date.valueOf(p.getCreatedAt()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    p.setId(id);
                    return id;
                }
            }
            throw new SqlExecutionException("Не удалось получить id проекта");
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при добавлении проекта", e);
        }
    }

    private Project mapRow(ResultSet rs) throws SQLException {
        return new Project(
                rs.getInt("id"),
                rs.getInt("tech_task_id"),
                rs.getBigDecimal("cost"),
                rs.getDate("created_at").toLocalDate()
        );
    }
}