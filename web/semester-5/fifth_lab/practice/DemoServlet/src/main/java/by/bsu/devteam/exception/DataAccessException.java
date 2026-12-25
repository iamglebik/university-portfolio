package by.bsu.devteam.exception;

public class DataAccessException extends DaoException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
    public DataAccessException(String message) {
        super(message);
    }
}