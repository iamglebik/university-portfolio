package by.bsu.devteam.dao;

import by.bsu.devteam.connector.JdbcConnector;
import by.bsu.devteam.entity.Assignment;
import by.bsu.devteam.exception.SqlExecutionException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AssignmentDao {

    private static final String SQL_FIND_ALL =
            "SELECT id, project_id, developer_id, hours FROM assignment ORDER BY id";

    private static final String SQL_FIND_BY_PROJECT =
            "SELECT id, project_id, developer_id, hours FROM assignment WHERE project_id = ?";

    private static final String SQL_FIND_BY_DEVELOPER =
            "SELECT id, project_id, developer_id, hours FROM assignment WHERE developer_id = ?";

    private static final String SQL_INSERT =
            "INSERT INTO assignment (project_id, developer_id, hours) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE_HOURS =
            "UPDATE assignment SET hours = ? WHERE id = ?";

    public List<Assignment> findAll() {
        List<Assignment> list = new ArrayList<>();
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при получении списка назначений", e);
        }
        return list;
    }

    public List<Assignment> findByProject(int projectId) {
        return findByIntParam(SQL_FIND_BY_PROJECT, projectId, "проекта");
    }

    public List<Assignment> findByDeveloper(int developerId) {
        return findByIntParam(SQL_FIND_BY_DEVELOPER, developerId, "разработчика");
    }

    private List<Assignment> findByIntParam(String sql, int value, String label) {
        List<Assignment> list = new ArrayList<>();
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при получении назначений " + label + " id=" + value, e);
        }
        return list;
    }

    public int insert(Assignment a) {
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getProjectId());
            ps.setInt(2, a.getDeveloperId());
            ps.setInt(3, a.getHours());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    a.setId(id);
                    return id;
                }
            }
            throw new SqlExecutionException("Не удалось получить id назначения");
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при назначении разработчика на проект", e);
        }
    }

    public void updateHours(int assignmentId, int hours) {
        try (Connection c = JdbcConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_UPDATE_HOURS)) {
            ps.setInt(1, hours);
            ps.setInt(2, assignmentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new SqlExecutionException("Ошибка при обновлении часов назначения id=" + assignmentId, e);
        }
    }

    private Assignment mapRow(ResultSet rs) throws SQLException {
        return new Assignment(
                rs.getInt("id"),
                rs.getInt("project_id"),
                rs.getInt("developer_id"),
                rs.getInt("hours")
        );
    }
}