package by.bsu.devteam.connector;

import by.bsu.devteam.pool.DataSource;
import by.bsu.devteam.pool.MyConnectionPool;
import java.sql.Connection;
import java.sql.SQLException;

public class JdbcConnector {

    public static Connection getConnection() throws SQLException {
        return DataSource.getConnection();
    }
}