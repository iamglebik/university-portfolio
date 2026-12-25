package by.bsu.devteam.pool;

import by.bsu.devteam.exception.DataAccessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class MyConnectionPool {

    private static final Logger log = LoggerFactory.getLogger(MyConnectionPool.class);
    private static MyConnectionPool instance;

    private final BlockingQueue<Connection> physicalConnections;
    private final int poolSize;
    private final String url;
    private final String user;
    private final String password;

    private MyConnectionPool() {
        Properties props = loadProperties();

        try {
            this.poolSize = Integer.parseInt(props.getProperty("db.pool.size", "5"));
        } catch (NumberFormatException e) {
            throw new DataAccessException("Неверный формат db.pool.size", e);
        }

        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.user");
        this.password = props.getProperty("db.password");

        if (url == null || user == null || password == null) {
            throw new DataAccessException("В database.properties не хватает обязательных параметров");
        }

        this.physicalConnections = new ArrayBlockingQueue<>(poolSize);
        init();
    }

    public static synchronized MyConnectionPool getInstance() {
        if (instance == null) {
            instance = new MyConnectionPool();
        }
        return instance;
    }

    private void init() {
        try {
            for (int i = 0; i < poolSize; i++) {
                physicalConnections.offer(DriverManager.getConnection(url, user, password));
            }
            log.info("MyConnectionPool инициализирован. Создано физических соединений: {}", poolSize);
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось подключиться к БД при создании пула: " + e.getMessage(), e);
        }
    }

    public Connection getConnection() {
        try {
            Connection physical = physicalConnections.take();
            log.debug("Выдано соединение из пула. Осталось свободных: {}", physicalConnections.size());
            return PooledConnection.createProxy(physical, this);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DataAccessException("Поток был прерван во время ожидания соединения из пула", e);
        }
    }

    public void releaseConnection(Connection physical) {
        if (physical != null) {
            try {
                if (physical.isClosed()) {
                    physicalConnections.offer(DriverManager.getConnection(url, user, password));
                } else {
                    physicalConnections.offer(physical);
                }
                log.debug("Соединение возвращено в пул. Свободно: {}", physicalConnections.size());
            } catch (SQLException e) {
                log.warn("Не удалось вернуть соединение, создаем новое. Причина: {}", e.getMessage());
            }
        }
    }

    public void shutdown() {
        log.info("Завершение работы MyConnectionPool...");
        for (Connection c : physicalConnections) {
            try {
                c.close();
            } catch (SQLException e) {
                log.warn("Ошибка при закрытии физического соединения: {}", e.getMessage());
            }
        }
        physicalConnections.clear();
    }

    private static Properties loadProperties() {
        try (InputStream in = MyConnectionPool.class.getClassLoader().getResourceAsStream("database.properties")) {
            if (in == null) {
                throw new DataAccessException("Файл database.properties не найден в resources");
            }
            Properties props = new Properties();
            props.load(in);
            return props;
        } catch (IOException e) {
            throw new DataAccessException("Ошибка ввода-вывода при чтении database.properties", e);
        }
    }
}