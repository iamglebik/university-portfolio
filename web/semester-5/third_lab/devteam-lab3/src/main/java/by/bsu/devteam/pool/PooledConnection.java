package by.bsu.devteam.pool;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;

public class PooledConnection implements InvocationHandler {

    private final Connection physicalConnection;
    private final MyConnectionPool pool;

    private PooledConnection(Connection physicalConnection, MyConnectionPool pool) {
        this.physicalConnection = physicalConnection;
        this.pool = pool;
    }

    public static Connection createProxy(Connection physicalConnection, MyConnectionPool pool) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class[]{Connection.class},
                new PooledConnection(physicalConnection, pool)
        );
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if ("close".equals(method.getName())) {
            return method.invoke(this, args);
        }
        return method.invoke(physicalConnection, args);
    }

    public void close() {
        try {
            if (!physicalConnection.isClosed()) {
                pool.releaseConnection(physicalConnection);
            } else {
                pool.releaseConnection(null);
            }
        } catch (SQLException e) {
            pool.releaseConnection(null);
        }
    }
}