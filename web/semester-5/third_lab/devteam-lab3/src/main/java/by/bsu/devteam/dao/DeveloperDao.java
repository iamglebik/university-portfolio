package by.bsu.devteam.dao;

import by.bsu.devteam.connector.JdbcConnector;
import by.bsu.devteam.entity.Developer;
import by.bsu.devteam.exception.SqlExecutionException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DeveloperDao {

    private static final String SQL_FIND_ALL =
            "SELECT id, full_name, qualification, busy FROM developer ORDER BY id";

    private static final String SQL_FIND_BY_ID =
            "SELECT id, full_name, qualification, busy FROM developer WHERE id = ?";

    private static final String SQL_FIND_BY_PROJECT =
            "SELECT d.id, d.full_name, d.qualification, d.busy " +
                    "FROM developer d " +
                    "JOIN assignment a ON a.developer_id = d.id " +
                    "WHERE a.project_id = ? " +
                    "ORDER BY d.id";

    private static final String SQL_INSERT =
            "INSERT INTO developer (full_name, qualification, busy) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE_BUSY =
            "UPDATE developer SET busy = ? WHERE id = ?";

    public List<Developer> findAll() {
        List<Developer> list = new ArrayList<>();
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при получении списка разработчиков", e);
        }
        return list;
    }

    public Optional<Developer> findById(int id) {
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при поиске разработчика id=" + id, e);
        }
        return Optional.empty();
    }

    public List<Developer> findByProject(int projectId) {
        List<Developer> list = new ArrayList<>();
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_PROJECT)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при получении разработчиков проекта id=" + projectId, e);
        }
        return list;
    }

    public int insert(Developer d) {
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, d.getFullName());
            ps.setString(2, d.getQualification());
            ps.setBoolean(3, d.isBusy());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    d.setId(id);
                    return id;
                }
            }
            throw new SqlExecutionException("Не удалось получить id разработчика");
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при добавлении разработчика", e);
        }
    }

    public void updateBusy(int developerId, boolean busy) {
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_UPDATE_BUSY)) {
            ps.setBoolean(1, busy);
            ps.setInt(2, developerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при обновлении занятости разработчика id=" + developerId, e);
        }
    }

    private Developer mapRow(ResultSet rs) throws SQLException {
        return new Developer(
                rs.getInt("id"),
                rs.getString("full_name"),
                rs.getString("qualification"),
                rs.getBoolean("busy")
        );
    }
}