package by.bsu.devteam.exception;

public class SqlExecutionException extends DaoException {
    public SqlExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
    public SqlExecutionException(String message) {
        super(message);
    }
}