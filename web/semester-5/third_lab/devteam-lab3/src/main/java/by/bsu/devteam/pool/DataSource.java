package by.bsu.devteam.pool;

import by.bsu.devteam.exception.DataAccessException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DataSource {

    private static final Logger log = LoggerFactory.getLogger(DataSource.class);
    private static HikariDataSource hikariDataSource;

    static {
        init();
    }

    private static void init() {
        Properties props = new Properties();
        try (InputStream in = DataSource.class.getClassLoader().getResourceAsStream("database.properties")) {
            if (in == null) {
                throw new DataAccessException("Файл database.properties не найден");
            }
            props.load(in);
        } catch (IOException e) {
            throw new DataAccessException("Ошибка чтения database.properties", e);
        }

        try {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(props.getProperty("db.url"));
            config.setUsername(props.getProperty("db.user"));
            config.setPassword(props.getProperty("db.password"));
            config.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.pool.size", "5")));
            config.setPoolName("HikariPool-DevTeam");
            config.setConnectionTimeout(30000);

            hikariDataSource = new HikariDataSource(config);
            log.info("HikariDataSource успешно инициализирован");

        } catch (NumberFormatException e) {
            throw new DataAccessException("Неверный формат db.pool.size в настройках", e);
        } catch (RuntimeException e) {
            throw new DataAccessException("Не удалось запустить пул HikariCP: " + e.getMessage(), e);
        }
    }

    public static java.sql.Connection getConnection() throws java.sql.SQLException {
        return hikariDataSource.getConnection();
    }

    public static void shutdown() {
        if (hikariDataSource != null && !hikariDataSource.isClosed()) {
            hikariDataSource.close();
            log.info("HikariDataSource закрыт");
        }
    }
}