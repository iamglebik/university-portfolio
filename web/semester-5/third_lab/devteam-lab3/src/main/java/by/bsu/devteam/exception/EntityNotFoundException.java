package by.bsu.devteam.exception;

public class EntityNotFoundException extends DaoException {
    public EntityNotFoundException(String message) {
        super(message);
    }
}